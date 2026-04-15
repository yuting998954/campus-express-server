package com.campus.express.domain.vo.ext;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class OrderDetailVO {
    private Long orderId;
    private Long publisherId;
    private Long runnerId;
    private String pickupAddress;
    private String deliveryAddress;
    private Integer packageCount;
    private String pickupCode;
    private BigDecimal rewardAmount;
    private String expectedDeliveryTime;
    private String remark;
    private String status;
    private Integer version;
    private LocalDateTime createTime;
    private Map<String, Boolean> actions;
}
