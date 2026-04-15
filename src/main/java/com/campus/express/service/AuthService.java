package com.campus.express.service;

import com.campus.express.domain.dto.auth.LoginRequest;
import com.campus.express.domain.dto.auth.RegisterRequest;
import com.campus.express.domain.vo.LoginResponse;
import com.campus.express.domain.vo.UserInfoVO;

public interface AuthService {
    /**
     * 用户注册并返回登录态信息。
     */
    LoginResponse register(RegisterRequest request);

    /**
     * 用户登录并返回登录态信息。
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户退出登录并清理 token。
     */
    void logout(String authorization);

    /**
     * 根据 token 获取当前登录用户信息。
     */
    UserInfoVO getCurrentUserInfo(String authorization);
}
