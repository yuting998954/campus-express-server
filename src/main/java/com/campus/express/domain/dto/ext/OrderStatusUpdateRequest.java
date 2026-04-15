package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OrderStatusUpdateRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    @NotBlank(message = "进度状态不能为空")
    private String progressStatus; // picked/shipping/delivered
    private String proofImagePath;
}
