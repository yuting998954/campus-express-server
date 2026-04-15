package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class AuthStatusVO {
    private Long authId;
    private Integer status;          // Authentication表的状态：0-待审核 1-通过 2-驳回
    private Integer verifyStatus;   // SysUser.verifyStatus：0-未提交 1-待审核 2-通过 3-驳回
    private String statusLabel;
    private String auditRemark;
    private String submitTime;
    private String auditTime;

    // 回显字段
    private String realName;
    private String code;
    private Integer cardType;
    private String idCardFront;
    private String idCardBack;
    private String studentCard;
}
