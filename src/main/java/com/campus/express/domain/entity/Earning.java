package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("earning")
public class Earning {

    @TableId(value = "earning_id", type = IdType.AUTO)
    private Long earningId;

    @TableField("order_id")
    private Long orderId;

    @TableField("courier_id")
    private Long courierId;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("create_time")
    private LocalDateTime createTime;
}
