package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.domain.dto.ext.ChatReadRequest;
import com.campus.express.domain.dto.ext.ChatSendRequest;
import com.campus.express.domain.vo.ext.ChatMessageVO;
import com.campus.express.service.ExtBizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ExtBizService extBizService;

    /**
     * 发送聊天消息。
     */
    @PostMapping("/send")
    public Result<ChatMessageVO> send(@RequestHeader("Authorization") String authorization,
                                      @Valid @RequestBody ChatSendRequest request) {
        return Result.ok(extBizService.sendChat(authorization, request));
    }

    /**
     * 分页查询聊天历史记录。
     */
    @GetMapping("/history")
    public Result<PageResult<ChatMessageVO>> history(@RequestHeader("Authorization") String authorization,
                                                     @RequestParam Long orderId,
                                                     @RequestParam(required = false) Integer pageNum,
                                                     @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.chatHistory(authorization, orderId, pageNum, pageSize));
    }

    /**
     * 标记聊天消息为已读。
     */
    @PutMapping("/read")
    public Result<Void> read(@RequestHeader("Authorization") String authorization,
                             @Valid @RequestBody ChatReadRequest request) {
        extBizService.readChat(authorization, request);
        return Result.ok(null);
    }
}
