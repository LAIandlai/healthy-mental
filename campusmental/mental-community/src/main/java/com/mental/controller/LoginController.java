package com.mental.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.BusinessException;
import com.mental.common.Result;
import com.mental.dto.LoginDTO;
import com.mental.dto.RegisterDTO;
import com.mental.dto.SendCodeDTO;
import com.mental.entity.User;
import com.mental.mapper.UserMapper;
import com.mental.util.JwtUtil;
import com.mental.vo.CodeVO;
import com.mental.vo.RegisterVerifyHintVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
public class LoginController {

    private static final String REGISTER_CODE_KEY_PREFIX = "mental:verify:register:";
    private static final String REGISTER_CODE_SEND_LIMIT_KEY_PREFIX = "mental:verify:register:send:limit:";
    private static final String REGISTER_CODE_ERROR_COUNT_KEY_PREFIX = "mental:verify:register:error:";
    private static final String REGISTER_CODE_LOCK_KEY_PREFIX = "mental:verify:register:lock:";
    private static final int CODE_EXPIRE_SECONDS = 300;
    private static final int CODE_SEND_INTERVAL_SECONDS = 60;
    private static final int CODE_MAX_ERROR_TIMES = 5;
    private static final int CODE_ERROR_COUNT_EXPIRE_SECONDS = 600;
    private static final int CODE_LOCK_SECONDS = 600;

    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginController(UserMapper userMapper, StringRedisTemplate stringRedisTemplate) {
        this.userMapper = userMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDTO dto) {
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getStudentId, dto.getStudentId()));
        if (user == null) {
            throw new BusinessException("学号或密码错误");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("学号或密码错误");
        }

        String role = user.getRole() != null ? user.getRole() : "student";
        String token = JwtUtil.generateToken(user.getId(), user.getStudentId(), role);
        return Result.success(token);
    }

    @PostMapping("/register/code")
    public Result<CodeVO> sendRegisterCode(@Valid @RequestBody SendCodeDTO dto) {
        String sendLimitKey = buildRegisterCodeSendLimitKey(dto.getStudentId());
        Boolean canSend = stringRedisTemplate.opsForValue().setIfAbsent(
                sendLimitKey, "1", CODE_SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(canSend)) {
            throw new BusinessException("验证码发送过于频繁，请稍后再试");
        }

        String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        stringRedisTemplate.opsForValue().set(
                buildRegisterCodeKey(dto.getStudentId()),
                code,
                CODE_EXPIRE_SECONDS,
                TimeUnit.SECONDS
        );
        // 模拟验证码：前端可直接显示该验证码，无需真实短信通道。
        CodeVO codeVO = new CodeVO();
        codeVO.setCode(code);
        codeVO.setExpireSeconds(CODE_EXPIRE_SECONDS);
        return Result.success(codeVO);
    }

    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        String lockKey = buildRegisterCodeLockKey(dto.getStudentId());
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(lockKey))) {
            throw new BusinessException("验证码错误次数过多，请稍后再试", buildLockedHint(lockKey));
        }

        String codeKey = buildRegisterCodeKey(dto.getStudentId());
        String cachedCode = stringRedisTemplate.opsForValue().get(codeKey);
        if (cachedCode == null || !cachedCode.equals(dto.getCode())) {
            RegisterVerifyHintVO hint = handleRegisterCodeError(dto.getStudentId(), lockKey);
            throw new BusinessException("验证码错误或已过期", hint);
        }

        User exists = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getStudentId, dto.getStudentId()));
        if (exists != null) {
            throw new BusinessException("该学号已注册");
        }

        User user = new User();
        user.setStudentId(dto.getStudentId());
        user.setNickname("同学" + dto.getStudentId());
        user.setRole("student");
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userMapper.insert(user);

        stringRedisTemplate.delete(codeKey);
        stringRedisTemplate.delete(buildRegisterCodeErrorCountKey(dto.getStudentId()));
        stringRedisTemplate.delete(lockKey);
        return Result.success(null);
    }

    private static String buildRegisterCodeKey(String studentId) {
        return REGISTER_CODE_KEY_PREFIX + studentId;
    }

    private RegisterVerifyHintVO handleRegisterCodeError(String studentId, String lockKey) {
        String errorCountKey = buildRegisterCodeErrorCountKey(studentId);
        Long errorTimes = stringRedisTemplate.opsForValue().increment(errorCountKey);
        if (errorTimes != null && errorTimes == 1L) {
            stringRedisTemplate.expire(errorCountKey, CODE_ERROR_COUNT_EXPIRE_SECONDS, TimeUnit.SECONDS);
        }
        if (errorTimes != null && errorTimes >= CODE_MAX_ERROR_TIMES) {
            stringRedisTemplate.opsForValue().set(lockKey, "1", CODE_LOCK_SECONDS, TimeUnit.SECONDS);
            stringRedisTemplate.delete(errorCountKey);
            return buildLockedHint(lockKey);
        }
        RegisterVerifyHintVO hint = new RegisterVerifyHintVO();
        int failed = errorTimes == null ? 0 : errorTimes.intValue();
        hint.setRemainingAttempts(Math.max(CODE_MAX_ERROR_TIMES - failed, 0));
        hint.setLockSeconds(0);
        return hint;
    }

    private RegisterVerifyHintVO buildLockedHint(String lockKey) {
        Long ttl = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
        RegisterVerifyHintVO hint = new RegisterVerifyHintVO();
        hint.setRemainingAttempts(0);
        hint.setLockSeconds(ttl == null || ttl < 0 ? CODE_LOCK_SECONDS : ttl.intValue());
        return hint;
    }

    private static String buildRegisterCodeSendLimitKey(String studentId) {
        return REGISTER_CODE_SEND_LIMIT_KEY_PREFIX + studentId;
    }

    private static String buildRegisterCodeErrorCountKey(String studentId) {
        return REGISTER_CODE_ERROR_COUNT_KEY_PREFIX + studentId;
    }

    private static String buildRegisterCodeLockKey(String studentId) {
        return REGISTER_CODE_LOCK_KEY_PREFIX + studentId;
    }
}
