package com.mental.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.BusinessException;
import com.mental.common.Result;
import com.mental.dto.LoginDTO;
import com.mental.dto.RegisterDTO;
import com.mental.dto.SendCodeDTO;
import com.mental.entity.Counselor;
import com.mental.entity.User;
import com.mental.mapper.CounselorMapper;
import com.mental.mapper.UserMapper;
import com.mental.util.JwtUtil;
import com.mental.context.UserContext;
import com.mental.vo.CodeVO;
import com.mental.vo.RegisterVerifyHintVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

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
    private final CounselorMapper counselorMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginController(UserMapper userMapper, CounselorMapper counselorMapper,
                          StringRedisTemplate stringRedisTemplate) {
        this.userMapper = userMapper;
        this.counselorMapper = counselorMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDTO dto) {
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUserId, dto.getUserId()));
        if (user == null) {
            throw new BusinessException("用户ID或密码错误");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户ID或密码错误");
        }

        String role = user.getRole() != null ? user.getRole() : "student";
        String token = JwtUtil.generateToken(user.getId(), user.getUserId(), role);
        return Result.success(token);
    }

    @GetMapping("/user/me")
    public Result<Map<String, Object>> currentUser() {
        Long userId = UserContext.requireUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("userId", user.getUserId());
        map.put("nickname", user.getNickname());
        map.put("role", user.getRole() != null ? user.getRole() : "student");
        return Result.success(map);
    }

    @PostMapping("/register/code")
    public Result<CodeVO> sendRegisterCode(@Valid @RequestBody SendCodeDTO dto) {
        String sendLimitKey = buildRegisterCodeSendLimitKey(dto.getUserId());
        Boolean canSend = stringRedisTemplate.opsForValue().setIfAbsent(
                sendLimitKey, "1", CODE_SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(canSend)) {
            throw new BusinessException("验证码发送过于频繁，请稍后再试");
        }

        String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        stringRedisTemplate.opsForValue().set(
                buildRegisterCodeKey(dto.getUserId()),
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
        String lockKey = buildRegisterCodeLockKey(dto.getUserId());
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(lockKey))) {
            throw new BusinessException("验证码错误次数过多，请稍后再试", buildLockedHint(lockKey));
        }

        String codeKey = buildRegisterCodeKey(dto.getUserId());
        String cachedCode = stringRedisTemplate.opsForValue().get(codeKey);
        if (cachedCode == null || !cachedCode.equals(dto.getCode())) {
            RegisterVerifyHintVO hint = handleRegisterCodeError(dto.getUserId(), lockKey);
            throw new BusinessException("验证码错误或已过期", hint);
        }

        User exists = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUserId, dto.getUserId()));
        if (exists != null) {
            throw new BusinessException("该用户ID已注册");
        }

        String role = dto.getRole();
        if (role == null || role.isBlank()) {
            role = "student";
        }
        if (!"student".equals(role) && !"counselor".equals(role)) {
            throw new BusinessException("角色无效，仅支持 student 或 counselor");
        }

        User user = new User();
        user.setUserId(dto.getUserId());
        user.setNickname(("counselor".equals(role) ? "咨询师" : "同学") + dto.getUserId());
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userMapper.insert(user);

        // 注册为咨询师时，同步创建咨询师档案
        if ("counselor".equals(role)) {
            Counselor counselor = new Counselor();
            counselor.setUserId(user.getId());
            counselor.setName(user.getNickname());
            counselorMapper.insert(counselor);
        }

        stringRedisTemplate.delete(codeKey);
        stringRedisTemplate.delete(buildRegisterCodeErrorCountKey(dto.getUserId()));
        stringRedisTemplate.delete(lockKey);
        return Result.success(null);
    }

    private static String buildRegisterCodeKey(String userId) {
        return REGISTER_CODE_KEY_PREFIX + userId;
    }

    private RegisterVerifyHintVO handleRegisterCodeError(String userId, String lockKey) {
        String errorCountKey = buildRegisterCodeErrorCountKey(userId);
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

    private static String buildRegisterCodeSendLimitKey(String userId) {
        return REGISTER_CODE_SEND_LIMIT_KEY_PREFIX + userId;
    }

    private static String buildRegisterCodeErrorCountKey(String userId) {
        return REGISTER_CODE_ERROR_COUNT_KEY_PREFIX + userId;
    }

    private static String buildRegisterCodeLockKey(String userId) {
        return REGISTER_CODE_LOCK_KEY_PREFIX + userId;
    }
}
