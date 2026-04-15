package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.domain.dto.auth.LoginRequest;
import com.campus.express.domain.dto.auth.RegisterRequest;
import com.campus.express.domain.dto.ext.AdminLoginRequest;
import com.campus.express.domain.dto.ext.AuthAuditRequest;
import com.campus.express.domain.dto.ext.AuthSubmitRequest;
import com.campus.express.domain.dto.ext.UserStatusRequest;
import com.campus.express.domain.vo.LoginResponse;
import com.campus.express.domain.vo.UserInfoVO;
import com.campus.express.domain.vo.ext.AdminInfoVO;
import com.campus.express.domain.vo.ext.AuthApplyVO;
import com.campus.express.domain.vo.ext.AuthStatusVO;
import com.campus.express.domain.vo.ext.DashboardOverview;
import com.campus.express.domain.vo.ext.StatusDistributionItem;
import com.campus.express.domain.vo.ext.TrendItem;
import com.campus.express.service.AuthService;
import com.campus.express.service.ExtBizService;

import javax.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final ExtBizService extBizService;

    /**
     * 用户注册接口，注册成功后直接返回登录态。
     */
    @PostMapping("/api/auth/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(authService.register(request));
    }

    /**
     * 用户登录接口，校验账号密码后返回 token。
     */
    @PostMapping("/api/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    /**
     * 用户退出登录接口，移除当前 token。
     */
    @PostMapping("/api/auth/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(authorization);
        return Result.ok(null);
    }

    /**
     * 获取当前登录用户信息。
     */
    @GetMapping("/api/auth/me")
    public Result<UserInfoVO> me(@RequestHeader("Authorization") String authorization) {
        return Result.ok(authService.getCurrentUserInfo(authorization));
    }

    /**
     * 兼容接口：获取当前登录用户信息。
     */
    @GetMapping("/api/user/info")
    public Result<UserInfoVO> info(@RequestHeader("Authorization") String authorization) {
        return Result.ok(authService.getCurrentUserInfo(authorization));
    }

    /**
     * 管理员登录接口。
     */
    @PostMapping("/api/admin/auth/login")
    public Result<LoginResponse> adminLogin(@Valid @RequestBody AdminLoginRequest request) {
        return Result.ok(extBizService.adminLogin(request));
    }

    /**
     * 管理员退出登录接口。
     */
    @PostMapping("/api/admin/auth/logout")
    public Result<Void> adminLogout(@RequestHeader("Authorization") String authorization) {
        extBizService.adminLogout(authorization);
        return Result.ok(null);
    }

    /**
     * 获取当前登录管理员信息。
     */
    @GetMapping("/api/admin/auth/me")
    public Result<AdminInfoVO> adminMe(@RequestHeader("Authorization") String authorization) {
        return Result.ok(extBizService.adminMe(authorization));
    }

    /**
     * 管理端分页查询用户列表，支持条件筛选。
     */
    @GetMapping("/api/auth/getUser")
    public Result<PageResult<UserInfoVO>> getUser(@RequestHeader("Authorization") String authorization,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Long id,
                                                   @RequestParam(required = false) String phone,
                                                   @RequestParam(required = false) Integer role,
                                                   @RequestParam(required = false) Integer status,
                                                   @RequestParam(required = false) Integer verifyStatus,
                                                   @RequestParam(required = false) Integer pageNum,
                                                   @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.getUser(authorization, keyword, id, phone, role, status, verifyStatus, pageNum, pageSize));
    }

    /**
     * 用户提交实名认证申请。
     */
    @PostMapping("/api/auth/submit")
    public Result<Void> submitAuth(@RequestHeader("Authorization") String authorization,
                                   @Valid @RequestBody AuthSubmitRequest request) {
        extBizService.submitAuth(authorization, request);
        return Result.ok(null);
    }

    /**
     * 用户查询本人实名认证状态。
     */
    @GetMapping("/api/auth/status")
    public Result<AuthStatusVO> authStatus(@RequestHeader("Authorization") String authorization) {
        return Result.ok(extBizService.authStatus(authorization));
    }

    /**
     * 获取认证详情（管理员端）。
     */
    @GetMapping("/api/admin/auth/info")
    public Result<AuthApplyVO> getAuthInfo(@RequestHeader("Authorization") String authorization,
                                            @RequestParam Long userId) {
        return Result.ok(extBizService.getAuthInfo(authorization, userId));
    }

    /**
     * 分页查询待审核实名认证申请列表。
     */
    @GetMapping("/api/admin/auth/pending")
    public Result<PageResult<AuthApplyVO>> pendingAuth(@RequestHeader("Authorization") String authorization,
                                                        @RequestParam(required = false) Integer pageNum,
                                                        @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.authPending(authorization, pageNum, pageSize));
    }

    /**
     * 审核实名认证申请（通过/驳回）。
     */
    @PutMapping("/api/admin/auth/audit")
    public Result<Void> auditAuth(@RequestHeader("Authorization") String authorization,
                                  @Valid @RequestBody AuthAuditRequest request) {
        extBizService.auditAuth(authorization, request);
        return Result.ok(null);
    }

    /**
     * 管理员修改用户状态（启用/禁用）。
     */
    @PutMapping("/api/admin/user/updateUserStatus")
    public Result<Void> updateUserStatus(@RequestHeader("Authorization") String authorization,
                                         @Valid @RequestBody UserStatusRequest request) {
        extBizService.updateUserStatus(authorization, request.getUserId(), request.getStatus());
        return Result.ok(null);
    }

    /**
     * 获取仪表盘概览数据。
     */
    @GetMapping("/api/admin/dashboard/overview")
    public Result<DashboardOverview> getDashboardOverview(@RequestHeader("Authorization") String authorization) {
        return Result.ok(extBizService.getDashboardOverview(authorization));
    }

    /**
     * 获取订单趋势数据。
     */
    @GetMapping("/api/admin/dashboard/order-trend")
    public Result<List<TrendItem>> getOrderTrend(@RequestHeader("Authorization") String authorization,
                                                  @RequestParam(required = false) Integer days) {
        return Result.ok(extBizService.getOrderTrend(authorization, days));
    }

    /**
     * 获取订单状态分布。
     */
    @GetMapping("/api/admin/dashboard/order-status-distribution")
    public Result<List<StatusDistributionItem>> getOrderStatusDistribution(@RequestHeader("Authorization") String authorization) {
        return Result.ok(extBizService.getOrderStatusDistribution(authorization));
    }
}
