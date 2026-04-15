package com.campus.express.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class AdminUser {
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long id;

    @TableField("account")
    private String account;

    private String phone;
    private String password;

    @TableField("user_type")
    private Integer role; // 2-管理员

    private String nickname;
    private Integer status; // 0-禁用,1-正常
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
