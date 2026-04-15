package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AuthAuditRequest {
    @NotNull(message = "认证ID不能为空")
    private Long authId;

    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus; // 1通过 2驳回

    private String auditRemark;
}
