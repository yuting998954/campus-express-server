package com.campus.express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.express.common.enums.UserRole;
import com.campus.express.domain.dto.auth.LoginRequest;
import com.campus.express.domain.dto.auth.RegisterRequest;
import com.campus.express.domain.entity.SysUser;
import com.campus.express.domain.vo.LoginResponse;
import com.campus.express.domain.vo.UserInfoVO;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.security.LoginUser;
import com.campus.express.security.TokenService;
import com.campus.express.service.AuthService;
import com.campus.express.util.Md5Util;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final TokenService tokenService;

    @Override
    public LoginResponse register(RegisterRequest request) {
        Integer userType = mapRoleToUserType(request.getRole());
        SysUser existed = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, request.getPhone())
                .eq(SysUser::getRole, userType));
        if (existed != null) {
            throw new RuntimeException("该手机号已注册");
        }

        SysUser user = new SysUser();
        user.setPhone(request.getPhone());
        user.setPassword(Md5Util.md5(request.getPassword()));
        user.setRole(userType);
        user.setAccount(genAccount(userType, request.getPhone()));
        user.setNickname("用户" + request.getPhone().substring(request.getPhone().length() - 4));
        user.setVerifyStatus(0);
        user.setCreditScore(100);
        user.setStatus(1);
        user.setBalance(java.math.BigDecimal.ZERO);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(user);

        return buildLoginResp(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Integer userType = mapRoleToUserType(request.getRole());
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, request.getPhone())
                .eq(SysUser::getRole, userType));
        if (user == null) {
            throw new RuntimeException("账号不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        String passwordMd5 = Md5Util.md5(request.getPassword());
        if (!passwordMd5.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        return buildLoginResp(user);
    }

    @Override
    public void logout(String authorization) {
        tokenService.removeToken(authorization);
    }

    @Override
    public UserInfoVO getCurrentUserInfo(String authorization) {
        LoginUser loginUser = tokenService.parseToken(authorization);
        if (loginUser == null) {
            throw new RuntimeException("未登录或token无效");
        }
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return toUserInfo(user);
    }

    private LoginResponse buildLoginResp(SysUser user) {
        Integer role = user.getRole();
        String token = tokenService.createToken(new LoginUser(user.getId(), role));
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserInfo(toUserInfo(user));
        return response;
    }

    private UserInfoVO toUserInfo(SysUser user) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        vo.setNickname(user.getNickname());
        vo.setVerifyStatus(user.getVerifyStatus());
        vo.setCreditScore(user.getCreditScore());
        vo.setStatus(user.getStatus());
        return vo;
    }

    private Integer mapRoleToUserType(Integer role) {
        if (role == null) {
            throw new RuntimeException("非法角色");
        }
        if (role == 0) {
            return 0;
        }
        if (role == 1) {
            return 1;
        }
        throw new RuntimeException("非法角色");
    }

//    private String userTypeToRoleString(Integer userType) {
//        if (userType == null) {
//            throw new RuntimeException("非法用户类型");
//        }
//        switch (userType) {
//            case 0:
//                return UserRole.USER.name();
//            case 1:
//                return UserRole.RUNNER.name();
//            default:
//                throw new RuntimeException("非法用户类型");
//        }
//    }

    private String genAccount(Integer userType, String phone) {
        String suffix = phone.substring(Math.max(0, phone.length() - 4));
        if (userType != null && userType == 1) {
            return "courier" + suffix;
        }
        return "user" + suffix;
    }
}
