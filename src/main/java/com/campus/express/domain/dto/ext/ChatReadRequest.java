package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ChatReadRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}
