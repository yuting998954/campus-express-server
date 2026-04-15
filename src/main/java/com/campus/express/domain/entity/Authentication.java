package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("authentication")
public class Authentication {
    @TableId(value = "auth_id", type = IdType.AUTO)
    private Long authId;

    @TableField("user_id")
    private Long userId;

    private String realName;

    // 存储Base64图片数据
    @TableField("id_card_front")
    private String idCardFront;

    @TableField("id_card_back")
    private String idCardBack;

    @TableField("student_card")
    private String studentCard;

    @TableField("card_type")
    private Integer cardType;

    private String code;

    private Integer status; // 0-待审核 1-通过 2-驳回

    @TableField("audit_remark")
    private String auditRemark;

    @TableField("audit_time")
    private LocalDateTime auditTime;

    @TableField("create_time")
    private LocalDateTime createTime;
}
