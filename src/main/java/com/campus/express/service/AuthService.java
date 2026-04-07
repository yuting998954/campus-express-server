package com.campus.express.service;

import com.campus.express.domain.dto.auth.LoginRequest;
import com.campus.express.domain.dto.auth.RegisterRequest;
import com.campus.express.domain.vo.LoginResponse;
import com.campus.express.domain.vo.UserInfoVO;

public interface AuthService {
    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void logout(String authorization);

    UserInfoVO getCurrentUserInfo(String authorization);
}
