package com.campus.express.domain.vo.admin;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminOrderVO {
    private Long orderId;
    private String orderNo;
    private Long publisherId;
    private String publisherNickname;
    private String publisherPhone;
    private Long runnerId;
    private String runnerNickname;
    private String runnerPhone;
    private String pickupAddress;
    private String deliveryAddress;
    private Integer packageCount;
    private String pickupCode;
    private BigDecimal rewardAmount;
    private String expectedDeliveryTime;
    private String remark;
    private Integer status;
    private String statusLabel;
    private String createTime;
    private String acceptTime;
    private String pickupTime;
    private String deliveryTime;
    private String confirmTime;
    private String updateTime;
    private Integer isUrgent;
    private String isUrgentLabel;
    private String pickupVoucher;
    private String deliveryVoucher;
}
