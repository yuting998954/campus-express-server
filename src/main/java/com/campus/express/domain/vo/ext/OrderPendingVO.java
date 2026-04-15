package com.campus.express.domain.vo.ext;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderPendingVO {
    private Long orderId;
    private Long publisherId;
    private String publisherName;
    private String publisherPhoneMasked;
    private String pickupAddress;
    private String deliveryAddress;
    private BigDecimal rewardAmount;
    private Double distanceKm;
    private String expectedDeliveryTime;
}
