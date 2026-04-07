package com.campus.express.controller;

import com.campus.express.common.Result;
import com.campus.express.domain.vo.UserInfoVO;
import com.campus.express.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @GetMapping("/info")
    public Result<UserInfoVO> info(@RequestHeader("Authorization") String authorization) {
        return Result.ok(authService.getCurrentUserInfo(authorization));
    }
}
