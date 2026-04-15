package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class SysUser {
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long id;

    @TableField("account")
    private String account;

    private String phone;
    private String password;

    @TableField("user_type")
    private Integer role; // 0-普通用户,1-代取人

    private String nickname;

    @TableField("auth_status")
    private Integer verifyStatus; // 0-未认证,1-待审核,2-已认证,3-驳回

    private Integer creditScore;

    @TableField("balance")
    private BigDecimal balance;

    private Integer status; // 0-禁用,1-正常

    @TableField("avatar")
    private String avatar;

    private BigDecimal rating;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
