package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class ChatMessageVO {
    private Long id;
    private Long orderId;
    private Long senderId;
    private Long receiverId;
    private String content;
    private Integer msgType;
    private String sendTime;
    private Boolean readFlag;
}
