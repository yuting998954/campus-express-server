package com.campus.express.domain.dto.auth;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "手机号不能为空")
    private String phone;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotNull(message = "角色不能为空")
    private Integer role; // 0:USER 1:RUNNER
}
