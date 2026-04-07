package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_info")
public class ExpressOrder {
    @TableId(value = "order_id", type = IdType.AUTO)
    private Long id;

    // 前端展示需要的订单号：order_no 在表里不存在，这里不参与数据库映射
    @TableField(exist = false)
    private String orderNo;

    @TableField("publisher_id")
    private Long userId;

    @TableField("courier_id")
    private Long runnerId;

    private String pickupCode;

    @TableField("package_count")
    private Integer quantity;

    // 表里没有 weight/urgent 字段，这些都用 remark 做编码/解码（供前端展示）
    @TableField(exist = false)
    private String weightType;

    @TableField("delivery_address")
    private String address;

    @TableField("pickup_address")
    private String pickupAddress;

    @TableField("expect_time")
    private LocalDateTime expectedTime;

    @TableField("reward_amount")
    private BigDecimal reward;

    @TableField(exist = false)
    private Integer urgent;

    @TableField(exist = false)
    private BigDecimal urgentFee;

    @TableField(exist = false)
    private BigDecimal totalAmount;

    @TableField("remark")
    private String notes;

    // 数据库订单状态（0-7），在 Service 层映射为前端需要的字符串状态
    @TableField("order_status")
    private Integer status;

    // 凭证/时间字段（用于后续取件/配送/确认流转）
    private String pickupVoucher;
    private String deliveryVoucher;
    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime confirmTime;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
