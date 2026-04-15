package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AuthSubmitRequest {
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private String idCardFront;

    private String idCardBack;

    private String studentCard;

    @NotNull(message = "证件类型不能为空")
    private Integer cardType;

    @NotBlank(message = "证件号码不能为空")
    private String code;
}
