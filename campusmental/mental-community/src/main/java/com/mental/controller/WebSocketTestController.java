package com.mental.controller;

import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.websocket.MentalWebSocketHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 推送测试：需登录后调用，向指定 userId 在线会话发送文本。
 */
@RestController
@RequestMapping("/api/websocket")
public class WebSocketTestController {

    private final MentalWebSocketHandler mentalWebSocketHandler;

    public WebSocketTestController(MentalWebSocketHandler mentalWebSocketHandler) {
        this.mentalWebSocketHandler = mentalWebSocketHandler;
    }

    @PostMapping("/test")
    public Result<Void> test(@RequestParam Long userId, @RequestParam String message) {
        UserContext.requireUserId();
        mentalWebSocketHandler.sendMessageToUser(userId, message);
        return Result.success(null);
    }
}
