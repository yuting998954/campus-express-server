package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("evaluation")
public class Evaluation {
    @TableId(value = "evaluation_id", type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("evaluator_id")
    private Long evaluatorId;

    @TableField("evaluatee_id")
    private Long evaluateeId;

    @TableField("star_rating")
    private Integer starRating;

    private String content;

    private String tags;

    @TableField("create_time")
    private LocalDateTime createTime;
}
