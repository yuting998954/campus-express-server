package com.campus.express.domain.dto.order;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderRequest {
    @NotBlank(message = "取件码不能为空")
    private String pickupCode;
    @NotNull(message = "包裹数量不能为空")
    @Min(value = 1, message = "包裹数量至少1")
    private Integer quantity;
    @NotBlank(message = "包裹类型不能为空")
    private String weightType;
    @NotBlank(message = "地址不能为空")
    private String address;
    @NotNull(message = "期望送达时间不能为空")
    private String expectedTime; // 支持 "yyyy-MM-dd HH:mm:ss" 或 "今天 18:00"/"明天 10:00"/"后天 09:30"
    @NotNull(message = "报酬不能为空")
    @DecimalMin(value = "0.01", message = "报酬必须大于0")
    private BigDecimal reward;
    @NotNull(message = "是否加急不能为空")
    private Boolean urgent;
    private String notes;
}
