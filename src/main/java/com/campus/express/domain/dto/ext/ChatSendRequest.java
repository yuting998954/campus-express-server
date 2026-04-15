package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ChatSendRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    @NotNull(message = "发送者ID不能为空")
    private Long senderId;
    @NotNull(message = "接收者ID不能为空")
    private Long receiverId;
    @NotBlank(message = "消息内容不能为空")
    private String content;
    @NotNull(message = "消息类型不能为空")
    private Integer msgType; // 0文字 1图片 2位置
    private String sendTime;
}
