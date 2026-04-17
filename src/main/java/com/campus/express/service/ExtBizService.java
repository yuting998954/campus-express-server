package com.campus.express.service;

import com.campus.express.common.PageResult;
import com.campus.express.domain.dto.admin.AdminOrderQuery;
import com.campus.express.domain.dto.ext.*;
import com.campus.express.domain.vo.LoginResponse;
import com.campus.express.domain.vo.UserInfoVO;
import com.campus.express.domain.vo.admin.AdminOrderVO;
import com.campus.express.domain.vo.ext.*;

import java.util.List;

public interface ExtBizService {
    /**
     * 管理员登录，返回管理员 token 与基础信息。
     */
    LoginResponse adminLogin(AdminLoginRequest request);

    /**
     * 管理员退出登录，移除当前 token。
     */
    void adminLogout(String authorization);

    /**
     * 获取当前登录管理员信息。
     */
    AdminInfoVO adminMe(String authorization);

    /**
     * 获取用户列表（管理员端，支持按ID/手机号/角色/状态/认证状态/关键词条件筛选，真分页）。
     */
    PageResult<UserInfoVO> getUser(String authorization, String keyword, Long id, String phone, Integer role, Integer status, Integer verifyStatus, Integer pageNum, Integer pageSize);

    /**
     * 提交实名认证申请。
     */
    void submitAuth(String authorization, AuthSubmitRequest request);

    /**
     * 管理员审核实名认证申请。
     */
    void auditAuth(String authorization, AuthAuditRequest request);

    /**
     * 查询当前用户实名认证进度。
     */
    AuthStatusVO authStatus(String authorization);

    /**
     * 获取用户认证详情（管理员端）。
     */
    AuthApplyVO getAuthInfo(String authorization, Long userId);

    /**
     * 管理员分页查询待审核实名认证列表。
     */
    PageResult<AuthApplyVO> authPending(String authorization, Integer pageNum, Integer pageSize);

    /**
     * 发布代取订单。
     */
    OrderDetailVO publishOrder(String authorization, PublishOrderRequest request);

    /**
     * 查询待接单列表（支持排序、分页）。
     */
    PageResult<OrderPendingVO> pendingOrders(String authorization, String sortBy, String order, Integer pageNum, Integer pageSize);

    /**
     * 管理员分页查询订单列表（支持按订单状态、发布者、接单人、订单号筛选，真实数据库分页）。
     */
    PageResult<AdminOrderVO> adminOrderList(String authorization, AdminOrderQuery query);

    /**
     * 承接订单（带 version 乐观锁）。
     */
    void acceptOrder(String authorization, AcceptOrderRequest request);

    /**
     * 发布者取消订单。
     */
    void cancelOrder(String authorization, CancelOrderRequest request);

    /**
     * 获取订单详情及当前用户可执行动作。
     */
    OrderDetailVO orderDetail(String authorization, Long orderId);

    /**
     * 代取员更新订单进度状态。
     */
    void updateOrderStatus(String authorization, OrderStatusUpdateRequest request);

    /**
     * 发布者确认收货并推进结算流程。
     */
    void confirmOrder(String authorization, Long orderId);

    /**
     * 发送聊天消息（同时触发 WebSocket 推送）。
     */
    ChatMessageVO sendChat(String authorization, ChatSendRequest request);

    /**
     * 分页查询聊天历史。
     */
    PageResult<ChatMessageVO> chatHistory(String authorization, Long orderId, Integer pageNum, Integer pageSize);

    /**
     * 标记消息为已读。
     */
    void readChat(String authorization, ChatReadRequest request);

    /**
     * 提交纠纷申诉。
     */
    void submitDispute(String authorization, DisputeSubmitRequest request);

    /**
     * 管理员分页查询纠纷列表。
     */
    PageResult<DisputeVO> disputeList(String authorization, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 获取纠纷详情（含证据与订单信息）。
     */
    DisputeDetailVO disputeDetail(String authorization, Long disputeId);

    /**
     * 管理员提交仲裁结果。
     */
    void arbitrate(String authorization, DisputeArbitrateRequest request);

    /**
     * 查询当前用户个人纠纷记录。
     */
    PageResult<DisputeVO> myDisputes(String authorization, Integer pageNum, Integer pageSize);

    /**
     * 提交订单评价。
     */
    void submitEval(String authorization, EvalSubmitRequest request);

    /**
     * 分页查询用户评价列表。
     */
    PageResult<EvalVO> evalList(String authorization, Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取评价统计（好评率、均分等）。
     */
    EvalStatisticsVO evalStatistics(String authorization, Long userId);

    /**
     * WebSocket 连接参数预检接口。
     */
    String wsConnect(String token, Long orderId, Long userId);

    /**
     * 管理员修改用户状态（启用/禁用）。
     */
    void updateUserStatus(String authorization, Long userId, Integer status);

    /**
     * 获取仪表盘概览数据。
     */
    DashboardOverview getDashboardOverview(String authorization);

    /**
     * 获取订单趋势数据。
     */
    List<TrendItem> getOrderTrend(String authorization, Integer days);

    /**
     * 获取订单状态分布。
     */
    List<StatusDistributionItem> getOrderStatusDistribution(String authorization);

    /**
     * 查询代取员收益列表。
     */
    PageResult<EarningVO> earningList(String authorization, Integer pageNum, Integer pageSize);

    /**
     * 获取代取员收益统计（总收入、今日收入）。
     */
    EarningStatisticsVO earningStatistics(String authorization);
}
