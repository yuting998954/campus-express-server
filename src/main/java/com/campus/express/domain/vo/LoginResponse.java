package com.campus.express.domain.vo;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private UserInfoVO userInfo;
}
