package com.campus.express.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private String pickupCode;
    private Integer quantity;
    private String weightLabel; // 轻件/中件/重件（前端展示用）
    private String weightValue; // light/medium/heavy（前端筛选用）
    private String address;
    private String expectedTime; // 前端展示需要“今天 18:00”这类字符串
    private BigDecimal reward; // 基础报酬（不含加急费）
    private Boolean isUrgent;
    private BigDecimal urgentFee;
    private BigDecimal totalReward; // 实付合计
    private String notes;
    private String status;
    private String statusLabel;
    private String createTime; // 前端展示用
}
