package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dispute")
public class Dispute {

    @TableId(value = "dispute_id", type = IdType.AUTO)
    private Long disputeId;

    @TableField("order_id")
    private Long orderId;

    @TableField("applicant_id")
    private Long applicantId;

    @TableField("respondent_id")
    private Long respondentId;

    @TableField("dispute_type")
    private Integer disputeType;

    @TableField("reason")
    private String reason;

    @TableField("evidence")
    private String evidence;

    @TableField("result")
    private String result;

    @TableField(value = "comment", exist = false)
    private String comment;

    @TableField("responsible_party")
    private Integer responsibleParty;

    @TableField("status")
    private Integer status;

    @TableField("admin_id")
    private Long adminId;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("handle_time")
    private LocalDateTime handleTime;
}
