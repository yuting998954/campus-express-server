package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PublishOrderRequest {
    @NotBlank(message = "取件地址不能为空")
    private String pickupAddress;
    @NotBlank(message = "送达地址不能为空")
    private String deliveryAddress;
    @NotNull(message = "包裹数量不能为空")
    @Min(value = 1, message = "包裹数量至少1")
    private Integer packageCount;
    @NotBlank(message = "取件码不能为空")
    private String pickupCode;
    @NotNull(message = "报酬不能为空")
    @DecimalMin(value = "0.01", message = "报酬必须大于0")
    private BigDecimal rewardAmount;
    @NotBlank(message = "期望送达时间不能为空")
    private String expectedDeliveryTime;
    private String remark;
}
