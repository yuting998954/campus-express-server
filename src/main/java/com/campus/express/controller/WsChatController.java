package com.campus.express.controller;

import com.campus.express.common.Result;
import com.campus.express.service.ExtBizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ws")
@RequiredArgsConstructor
public class WsChatController {
    private final ExtBizService extBizService;

    /**
     * WebSocket 连接参数预检查接口。
     */
    @GetMapping("/chat/check")
    public Result<String> connect(@RequestParam String token,
                                  @RequestParam Long orderId,
                                  @RequestParam Long userId) {
        return Result.ok(extBizService.wsConnect(token, orderId, userId));
    }
}
