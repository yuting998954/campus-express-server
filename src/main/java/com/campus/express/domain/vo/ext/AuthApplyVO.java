package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class AuthApplyVO {
    private Long authId;
    private Long userId;
    private String realName;
    private String idCardFront;
    private String idCardBack;
    private String studentCard;
    private Integer cardType;
    private String code;
    private Integer status;
    private String auditRemark;
    private String submitTime;
    private String auditTime;
}
