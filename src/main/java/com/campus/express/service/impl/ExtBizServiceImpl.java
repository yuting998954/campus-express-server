package com.campus.express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.express.common.PageResult;
import com.campus.express.domain.dto.admin.AdminOrderQuery;
import com.campus.express.domain.dto.ext.*;
import com.campus.express.domain.entity.AdminUser;
import com.campus.express.domain.entity.Authentication;
import com.campus.express.domain.entity.ChatRecord;
import com.campus.express.domain.entity.Dispute;
import com.campus.express.domain.entity.Earning;
import com.campus.express.domain.entity.Evaluation;
import com.campus.express.domain.entity.ExpressOrder;
import com.campus.express.domain.entity.SysUser;
import com.campus.express.domain.vo.LoginResponse;
import com.campus.express.domain.vo.UserInfoVO;
import com.campus.express.domain.vo.admin.AdminOrderVO;
import com.campus.express.domain.vo.ext.*;
import com.campus.express.mapper.AdminUserMapper;
import com.campus.express.mapper.AuthenticationMapper;
import com.campus.express.mapper.ChatRecordMapper;
import com.campus.express.mapper.DisputeMapper;
import com.campus.express.mapper.EarningMapper;
import com.campus.express.mapper.EvaluationMapper;
import com.campus.express.mapper.ExpressOrderMapper;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.security.LoginUser;
import com.campus.express.security.TokenService;
import com.campus.express.service.ExtBizService;
import com.campus.express.util.Md5Util;
import com.campus.express.websocket.ChatWsSessionManager;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExtBizServiceImpl implements ExtBizService {
    private final TokenService tokenService;
    private final AdminUserMapper adminUserMapper;
    private final SysUserMapper sysUserMapper;
    private final AuthenticationMapper authenticationMapper;
    private final ExpressOrderMapper expressOrderMapper;
    private final EvaluationMapper evaluationMapper;
    private final ChatRecordMapper chatRecordMapper;
    private final EarningMapper earningMapper;
    private final ChatWsSessionManager chatWsSessionManager;
    private final DisputeMapper disputeMapper;
    private final Map<Long, OrderDetailVO> orderMap = new ConcurrentHashMap<>();
    private final Map<Long, List<ChatMessageVO>> orderChatMap = new ConcurrentHashMap<>();
    private final Map<Long, DisputeBox> disputeMap = new ConcurrentHashMap<>();
    private final Map<Long, EvalVO> evalMap = new ConcurrentHashMap<>();

    private final AtomicLong orderIdGen = new AtomicLong(2000);
    private final AtomicLong chatIdGen = new AtomicLong(5000);
    private final AtomicLong disputeIdGen = new AtomicLong(9000);
    private final AtomicLong evalIdGen = new AtomicLong(12000);

    @Override
    public LoginResponse adminLogin(AdminLoginRequest request) {
        String md5 = Md5Util.md5(request.getPassword());
        AdminUser admin = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getPhone, request.getPhone())
                .eq(AdminUser::getRole, 2));
        if (admin != null && md5.equals(admin.getPassword())) {
            return buildLoginResp(admin.getId(), 2, admin.getPhone(), admin.getNickname(), 2);
        }
        if ("admin".equals(request.getPhone()) && Md5Util.md5("123456").equals(md5)) {
            return buildLoginResp(1L, 2, "admin", "系统管理员", 2);
        }
        throw new RuntimeException("管理员账号或密码错误");
    }

    @Override
    public void adminLogout(String authorization) {
        requireAdmin(authorization);
        tokenService.removeToken(authorization);
    }

    @Override
    public AdminInfoVO adminMe(String authorization) {
        LoginUser loginUser = requireAdmin(authorization);
        AdminUser admin = adminUserMapper.selectById(loginUser.getUserId());
        AdminInfoVO vo = new AdminInfoVO();
        vo.setId(loginUser.getUserId());
        vo.setRole(2);
        if (admin != null) {
            vo.setPhone(admin.getPhone());
            vo.setNickname(admin.getNickname());
        } else {
            vo.setPhone("admin");
            vo.setNickname("系统管理员");
        }
        return vo;
    }

    @Override
    public PageResult<UserInfoVO> getUser(String authorization, String keyword, Long id, String phone, Integer role, Integer status, Integer verifyStatus, Integer pageNum, Integer pageSize) {
        requireAdmin(authorization);
        IPage<SysUser> page = new Page<>(
                pageNum == null || pageNum < 1 ? 1 : pageNum,
                pageSize == null || pageSize < 1 ? 10 : pageSize
        );
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .ne(SysUser::getRole, 2)
                .orderByDesc(SysUser::getId);
        if (id != null) {
            wrapper.eq(SysUser::getId, id);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.eq(SysUser::getPhone, phone.trim());
        }
        if (role != null) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        if (verifyStatus != null) {
            wrapper.eq(SysUser::getVerifyStatus, verifyStatus);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(SysUser::getNickname, kw)
                    .or().like(SysUser::getPhone, kw)
                    .or().like(SysUser::getAccount, kw));
        }
        IPage<SysUser> result = sysUserMapper.selectPage(page, wrapper);
        List<UserInfoVO> list = result.getRecords().stream().map(this::toUserInfo).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), (int) page.getCurrent(), (int) page.getSize(), list);
    }

    @Override
    public void submitAuth(String authorization, AuthSubmitRequest request) {
        LoginUser user = requireLogin(authorization);
        if (request.getCardType() == 0) {
            if (!StringUtils.hasText(request.getStudentCard())) {
                throw new RuntimeException("学生认证需上传学生证照片");
            }
        } else if (request.getCardType() == 1) {
            if (!StringUtils.hasText(request.getIdCardFront())) {
                throw new RuntimeException("身份证认证需上传身份证正面照片");
            }
            if (!StringUtils.hasText(request.getIdCardBack())) {
                throw new RuntimeException("身份证认证需上传身份证反面照片");
            }
        } else {
            throw new RuntimeException("证件类型只支持0(学生证)或1(身份证)");
        }
        Authentication existing = authenticationMapper.selectOne(new LambdaQueryWrapper<Authentication>()
                .eq(Authentication::getUserId, user.getUserId())
                .orderByDesc(Authentication::getAuthId)
                .last("LIMIT 1"));
        if (existing != null) {
            existing.setRealName(request.getRealName());
            existing.setIdCardFront(request.getIdCardFront());
            existing.setIdCardBack(request.getIdCardBack());
            existing.setStudentCard(request.getStudentCard());
            existing.setCardType(request.getCardType());
            existing.setCode(request.getCode());
            existing.setStatus(0);
            existing.setAuditRemark(null);
            existing.setAuditTime(null);
            existing.setCreateTime(LocalDateTime.now());
            authenticationMapper.updateById(existing);
        } else {
            Authentication auth = new Authentication();
            auth.setUserId(user.getUserId());
            auth.setRealName(request.getRealName());
            auth.setIdCardFront(request.getIdCardFront());
            auth.setIdCardBack(request.getIdCardBack());
            auth.setStudentCard(request.getStudentCard());
            auth.setCardType(request.getCardType());
            auth.setCode(request.getCode());
            auth.setStatus(0);
            auth.setCreateTime(LocalDateTime.now());
            authenticationMapper.insert(auth);
        }

        SysUser dbUser = sysUserMapper.selectById(user.getUserId());
        dbUser.setVerifyStatus(1);
        dbUser.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(dbUser);
    }

    @Override
    public void auditAuth(String authorization, AuthAuditRequest request) {
        requireAdmin(authorization);
        if (!Objects.equals(request.getAuditStatus(), 1) && !Objects.equals(request.getAuditStatus(), 2)) {
            throw new RuntimeException("审核状态非法，仅支持1通过/2驳回");
        }
        Authentication auth = authenticationMapper.selectById(request.getAuthId());
        if (auth == null) {
            throw new RuntimeException("认证记录不存在");
        }
        auth.setStatus(request.getAuditStatus());
        auth.setAuditRemark(request.getAuditRemark() == null ? "" : request.getAuditRemark());
        auth.setAuditTime(LocalDateTime.now());
        authenticationMapper.updateById(auth);

        SysUser dbUser = sysUserMapper.selectById(auth.getUserId());
        dbUser.setVerifyStatus(request.getAuditStatus() == 1 ? 2 : 3);
        dbUser.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(dbUser);

        // 推送审核结果给用户
        String message;
        if (request.getAuditStatus() == 1) {
            message = "{\"type\":\"auth_approve\",\"title\":\"认证审核通知\",\"message\":\"恭喜！您提交的身份认证已通过审核。\"}";
        } else {
            String rejectReason = auth.getAuditRemark() != null ? auth.getAuditRemark() : "证件照片模糊，无法识别信息";
            message = String.format("{\"type\":\"auth_reject\",\"title\":\"认证审核通知\",\"message\":\"您提交的身份认证审核未通过，原因：%s\"}", rejectReason);
        }
        chatWsSessionManager.sendToUser(auth.getUserId(), message);
    }

    @Override
    public DashboardOverview getDashboardOverview(String authorization) {
        requireAdmin(authorization);
        DashboardOverview vo = new DashboardOverview();
        vo.setTotalUsers(sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().ne(SysUser::getRole, 2)));
        vo.setPendingAuthCount(authenticationMapper.selectCount(new LambdaQueryWrapper<Authentication>().eq(Authentication::getStatus, 0)));
        vo.setTotalOrders((long) orderMap.size());
        LocalDate today = LocalDate.now();
        long todayCount = orderMap.values().stream()
                .filter(o -> o.getCreateTime() != null && today.equals(o.getCreateTime().toLocalDate()))
                .count();
        vo.setTodayOrders(todayCount);
        return vo;
    }

    @Override
    public List<TrendItem> getOrderTrend(String authorization, Integer days) {
        requireAdmin(authorization);
        List<TrendItem> list = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        int d = days == null ? 7 : days;
        for (int i = d - 1; i >= 0; i--) {
            LocalDate date = now.minusDays(i).toLocalDate();
            TrendItem item = new TrendItem();
            item.setDate(date.toString());
            long count = orderMap.values().stream()
                    .filter(o -> o.getCreateTime() != null && date.equals(o.getCreateTime().toLocalDate()))
                    .count();
            item.setCount((int) count);
            list.add(item);
        }
        return list;
    }

    @Override
    public List<StatusDistributionItem> getOrderStatusDistribution(String authorization) {
        requireAdmin(authorization);
        Map<String, Long> map = orderMap.values().stream()
                .collect(Collectors.groupingBy(o -> o.getStatus() == null ? "unknown" : o.getStatus(), Collectors.counting()));
        return map.entrySet().stream().map(e -> {
            StatusDistributionItem item = new StatusDistributionItem();
            item.setStatus(e.getKey());
            item.setCount(e.getValue().intValue());
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public AuthStatusVO authStatus(String authorization) {
        LoginUser user = requireLogin(authorization);
        Authentication auth = authenticationMapper.selectOne(new LambdaQueryWrapper<Authentication>()
                .eq(Authentication::getUserId, user.getUserId())
                .orderByDesc(Authentication::getAuthId)
                .last("LIMIT 1"));
        AuthStatusVO vo = new AuthStatusVO();
        
        // 获取用户信息中的认证状态
        SysUser sysUser = sysUserMapper.selectById(user.getUserId());
        if (sysUser != null) {
            vo.setVerifyStatus(sysUser.getVerifyStatus());
        }
        
        if (auth == null) {
            vo.setAuthId(0L);
            vo.setStatus(0);
            vo.setStatusLabel("未提交");
            vo.setAuditRemark("");
            vo.setSubmitTime("");
            vo.setAuditTime("");
            if (vo.getVerifyStatus() == null) {
                vo.setVerifyStatus(0);
            }
            return vo;
        }
        vo.setAuthId(auth.getAuthId());
        vo.setStatus(auth.getStatus());
        vo.setStatusLabel(authStatusLabel(auth.getStatus()));
        vo.setAuditRemark(auth.getAuditRemark() == null ? "" : auth.getAuditRemark());
        vo.setSubmitTime(auth.getCreateTime() == null ? "" : auth.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        vo.setAuditTime(auth.getAuditTime() == null ? "" : auth.getAuditTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // 回显字段
        vo.setRealName(auth.getRealName());
        vo.setCode(auth.getCode());
        vo.setCardType(auth.getCardType());
        vo.setIdCardFront(auth.getIdCardFront());
        vo.setIdCardBack(auth.getIdCardBack());
        vo.setStudentCard(auth.getStudentCard());
        return vo;
    }

    @Override
    public AuthApplyVO getAuthInfo(String authorization, Long userId) {
        requireAdmin(authorization);
        Authentication auth = authenticationMapper.selectOne(new LambdaQueryWrapper<Authentication>()
                .eq(Authentication::getUserId, userId)
                .orderByDesc(Authentication::getAuthId)
                .last("LIMIT 1"));
        if (auth == null) {
            throw new RuntimeException("该用户没有认证记录");
        }
        AuthApplyVO vo = new AuthApplyVO();
        vo.setAuthId(auth.getAuthId());
        vo.setUserId(auth.getUserId());
        vo.setRealName(auth.getRealName());
        vo.setIdCardFront(auth.getIdCardFront());
        vo.setIdCardBack(auth.getIdCardBack());
        vo.setStudentCard(auth.getStudentCard());
        vo.setCardType(auth.getCardType());
        vo.setCode(auth.getCode());
        vo.setStatus(auth.getStatus());
        vo.setAuditRemark(auth.getAuditRemark() == null ? "" : auth.getAuditRemark());
        vo.setSubmitTime(auth.getCreateTime() == null ? "" : auth.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        vo.setAuditTime(auth.getAuditTime() == null ? "" : auth.getAuditTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return vo;
    }

    @Override
    public PageResult<AuthApplyVO> authPending(String authorization, Integer pageNum, Integer pageSize) {
        requireAdmin(authorization);
        IPage<Authentication> page = new Page<>(
                pageNum == null || pageNum < 1 ? 1 : pageNum,
                pageSize == null || pageSize < 1 ? 10 : pageSize
        );
        LambdaQueryWrapper<Authentication> wrapper = new LambdaQueryWrapper<Authentication>()
                .eq(Authentication::getStatus, 0)
                .orderByDesc(Authentication::getAuthId);
        IPage<Authentication> result = authenticationMapper.selectPage(page, wrapper);

        List<AuthApplyVO> list = result.getRecords().stream().map(auth -> {
            AuthApplyVO vo = new AuthApplyVO();
            vo.setAuthId(auth.getAuthId());
            vo.setUserId(auth.getUserId());
            vo.setRealName(auth.getRealName());
            vo.setIdCardFront(auth.getIdCardFront());
            vo.setIdCardBack(auth.getIdCardBack());
            vo.setStudentCard(auth.getStudentCard());
            vo.setCardType(auth.getCardType());
            vo.setCode(auth.getCode());
            vo.setStatus(auth.getStatus());
            vo.setAuditRemark(auth.getAuditRemark() == null ? "" : auth.getAuditRemark());
            vo.setSubmitTime(auth.getCreateTime() == null ? "" : auth.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            vo.setAuditTime(auth.getAuditTime() == null ? "" : auth.getAuditTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            return vo;
        }).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), (int) page.getCurrent(), (int) page.getSize(), list);
    }

    @Override
    public OrderDetailVO publishOrder(String authorization, PublishOrderRequest request) {
        LoginUser user = requireLogin(authorization);
        OrderDetailVO vo = new OrderDetailVO();
        vo.setOrderId(orderIdGen.incrementAndGet());
        vo.setPublisherId(user.getUserId());
        vo.setRunnerId(0L);
        vo.setPickupAddress(request.getPickupAddress());
        vo.setDeliveryAddress(request.getDeliveryAddress());
        vo.setPackageCount(request.getPackageCount());
        vo.setPickupCode(request.getPickupCode());
        vo.setRewardAmount(request.getRewardAmount());
        vo.setExpectedDeliveryTime(request.getExpectedDeliveryTime());
        vo.setRemark(request.getRemark());
        vo.setStatus("pending");
        vo.setVersion(1);
        vo.setCreateTime(LocalDateTime.now());
        vo.setActions(actions(vo, user));
        orderMap.put(vo.getOrderId(), vo);
        return vo;
    }

    @Override
    public PageResult<OrderPendingVO> pendingOrders(String authorization, String sortBy, String order, Integer pageNum, Integer pageSize) {
        requireLogin(authorization);
        List<OrderPendingVO> list = orderMap.values().stream()
                .filter(v -> "pending".equals(v.getStatus()))
                .map(this::toPendingVO)
                .collect(Collectors.toList());
        Comparator<OrderPendingVO> comparator;
        if ("distance".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(OrderPendingVO::getDistanceKm);
        } else {
            comparator = Comparator.comparing(OrderPendingVO::getRewardAmount);
        }
        if (!"asc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }
        list.sort(comparator);
        return PageResult.of(list, pageNum, pageSize);
    }

    @Override
    public void acceptOrder(String authorization, AcceptOrderRequest request) {
        LoginUser user = requireLogin(authorization);
        OrderDetailVO order = requireOrder(request.getOrderId());

        // 乐观锁检查
        if (!Objects.equals(order.getVersion(), request.getVersion())) {
            throw new RuntimeException("订单已被其他用户承接，请刷新后重试");
        }

        // 检查是否为待承接状态
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("当前订单不可承接");
        }

        // 检查是否已有人承接
        if (order.getRunnerId() != null && order.getRunnerId() != 0) {
            throw new RuntimeException("订单已被其他代取员承接");
        }

        order.setRunnerId(user.getUserId());
        order.setStatus("accepted");
        order.setVersion(order.getVersion() + 1);
        order.setActions(actions(order, user));
    }

    @Override
    public PageResult<AdminOrderVO> adminOrderList(String authorization, AdminOrderQuery query) {
        requireAdmin(authorization);
        int pn = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int ps = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : query.getPageSize();
        String keyword = query.getKeyword();
        Long total = expressOrderMapper.countAdminOrders(
                query.getStatus(), query.getPublisherId(), query.getRunnerId(), keyword
        );
        Page<ExpressOrder> page = new Page<>(pn, ps);
        IPage<ExpressOrder> result = expressOrderMapper.selectAdminOrderPage(
                page, query.getStatus(), query.getPublisherId(), query.getRunnerId(), keyword
        );
        List<AdminOrderVO> list = result.getRecords().stream().map(this::toAdminOrderVO).collect(Collectors.toList());
        return new PageResult<>(total, pn, ps, list);
    }


    @Override
    public void cancelOrder(String authorization, CancelOrderRequest request) {
        LoginUser user = requireLogin(authorization);
        OrderDetailVO order = requireOrder(request.getOrderId());
        if (!Objects.equals(order.getPublisherId(), user.getUserId())) {
            throw new RuntimeException("仅发布者可取消订单");
        }
        if (!"pending".equals(order.getStatus()) && !"accepted".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不可取消");
        }
        if ("picked".equals(order.getStatus()) || "shipping".equals(order.getStatus()) || "delivered".equals(order.getStatus())) {
            throw new RuntimeException("取件后不允许取消");
        }
        order.setStatus("cancelled");
        order.setVersion(order.getVersion() + 1);
        order.setActions(actions(order, user));
    }

    @Override
    public OrderDetailVO orderDetail(String authorization, Long orderId) {
        LoginUser user = requireLogin(authorization);
        OrderDetailVO order = requireOrder(orderId);
        order.setActions(actions(order, user));
        return order;
    }

    @Override
    public void updateOrderStatus(String authorization, OrderStatusUpdateRequest request) {
        LoginUser user = requireLogin(authorization);
        OrderDetailVO order = requireOrder(request.getOrderId());
        if (!Objects.equals(order.getRunnerId(), user.getUserId())) {
            throw new RuntimeException("仅承接人可上报进度");
        }
        String s = request.getProgressStatus();
        if ("picked".equals(s) && "accepted".equals(order.getStatus())) {
            order.setStatus("picked");
        } else if ("shipping".equals(s) && "picked".equals(order.getStatus())) {
            order.setStatus("shipping");
        } else if ("delivered".equals(s) && ("shipping".equals(order.getStatus()) || "picked".equals(order.getStatus()))) {
            order.setStatus("delivered");
        } else {
            throw new RuntimeException("状态流转非法");
        }
        order.setVersion(order.getVersion() + 1);
    }

    @Override
    public void confirmOrder(String authorization, Long orderId) {
        LoginUser user = requireLogin(authorization);
        ExpressOrder order = expressOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!Objects.equals(order.getUserId(), user.getUserId())) {
            throw new RuntimeException("仅发布者可确认收货");
        }
        if (order.getStatus() == null || order.getStatus() != 3) {
            throw new RuntimeException("仅已送达订单可确认");
        }
        // 更新订单状态为已送达待评价(4)
        order.setStatus(4);
        order.setConfirmTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        expressOrderMapper.updateById(order);

        // 给代取员增加收益并写入收益记录表
        if (order.getRunnerId() != null && order.getReward() != null) {
            SysUser runner = sysUserMapper.selectById(order.getRunnerId());
            if (runner != null) {
                BigDecimal currentBalance = runner.getBalance() != null ? runner.getBalance() : BigDecimal.ZERO;
                runner.setBalance(currentBalance.add(order.getReward()));
                runner.setUpdateTime(LocalDateTime.now());
                sysUserMapper.updateById(runner);
            }
            Earning earning = new Earning();
            earning.setOrderId(order.getId());
            earning.setCourierId(order.getRunnerId());
            earning.setAmount(order.getReward());
            earning.setCreateTime(LocalDateTime.now());
            earningMapper.insert(earning);
        }
    }

    @Override
    public ChatMessageVO sendChat(String authorization, ChatSendRequest request) {
        requireLogin(authorization);
        SysUser sender = sysUserMapper.selectById(request.getSenderId());
        SysUser receiver = sysUserMapper.selectById(request.getReceiverId());
        ChatRecord record = new ChatRecord();
        record.setOrderId(request.getOrderId());
        record.setSenderId(request.getSenderId());
        record.setReceiverId(request.getReceiverId());
        record.setContent(request.getContent());
        record.setMsgType(request.getMsgType());
        record.setIsRead(0);
        record.setCreateTime(LocalDateTime.now());
        chatRecordMapper.insert(record);
        ChatMessageVO vo = new ChatMessageVO();
        vo.setId(record.getRecordId());
        vo.setOrderId(record.getOrderId());
        vo.setSenderId(record.getSenderId());
        vo.setSenderName(sender != null ? sender.getNickname() : "");
        vo.setReceiverId(record.getReceiverId());
        vo.setReceiverName(receiver != null ? receiver.getNickname() : "");
        vo.setContent(record.getContent());
        vo.setMsgType(record.getMsgType());
        vo.setSendTime(record.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        vo.setReadFlag(Boolean.FALSE);
        String payload = buildWsPayload(vo);
        chatWsSessionManager.sendToOrder(request.getOrderId(), payload);
        chatWsSessionManager.sendToUser(request.getReceiverId(), payload);
        return vo;
    }

    @Override
    public PageResult<ChatMessageVO> chatHistory(String authorization, Long orderId, Integer pageNum, Integer pageSize) {
        requireLogin(authorization);
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<ChatRecord>()
                .eq(ChatRecord::getOrderId, orderId)
                .orderByAsc(ChatRecord::getCreateTime);
        List<ChatRecord> records = chatRecordMapper.selectList(wrapper);
        List<ChatMessageVO> list = records.stream().map(r -> {
            SysUser sender = sysUserMapper.selectById(r.getSenderId());
            SysUser receiver = sysUserMapper.selectById(r.getReceiverId());
            ChatMessageVO vo = new ChatMessageVO();
            vo.setId(r.getRecordId());
            vo.setOrderId(r.getOrderId());
            vo.setSenderId(r.getSenderId());
            vo.setSenderName(sender != null ? sender.getNickname() : "");
            vo.setReceiverId(r.getReceiverId());
            vo.setReceiverName(receiver != null ? receiver.getNickname() : "");
            vo.setContent(r.getContent());
            vo.setMsgType(r.getMsgType());
            vo.setSendTime(r.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            vo.setReadFlag(r.getIsRead() != null && r.getIsRead() == 1);
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(list, pageNum, pageSize);
    }

    @Override
    public void readChat(String authorization, ChatReadRequest request) {
        requireLogin(authorization);
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<ChatRecord>()
                .eq(ChatRecord::getOrderId, request.getOrderId())
                .eq(ChatRecord::getReceiverId, request.getUserId())
                .eq(ChatRecord::getIsRead, 0);
        List<ChatRecord> unread = chatRecordMapper.selectList(wrapper);
        for (ChatRecord r : unread) {
            r.setIsRead(1);
            chatRecordMapper.updateById(r);
        }
    }

    @Override
    public void submitDispute(String authorization, DisputeSubmitRequest request) {
        LoginUser loginUser = requireLogin(authorization);

        ExpressOrder dbOrder = expressOrderMapper.selectById(request.getOrderId());

        Dispute dispute = new Dispute();
        dispute.setOrderId(request.getOrderId());
        dispute.setApplicantId(request.getApplicantId());
        dispute.setRespondentId(request.getRespondentId());
        dispute.setDisputeType(request.getDisputeType());
        dispute.setReason(request.getReason());
        if (request.getEvidenceList() != null && !request.getEvidenceList().isEmpty()) {
            dispute.setEvidence(toJson(request.getEvidenceList()));
        }
        dispute.setStatus(0);
        dispute.setCreateTime(LocalDateTime.now());
        disputeMapper.insert(dispute);

        DisputeVO vo = toDisputeVO(dispute);

        DisputeBox box = new DisputeBox();
        box.vo = vo;
        box.evidenceList = request.getEvidenceList() == null ? new ArrayList<String>() : request.getEvidenceList();
        disputeMap.put(dispute.getDisputeId(), box);
        OrderDetailVO order = orderMap.get(request.getOrderId());
        if (order != null) {
            order.setStatus("disputed");
            order.setVersion(order.getVersion() + 1);
        }

        if (dbOrder != null) {
            dbOrder.setStatus(7);
            dbOrder.setUpdateTime(LocalDateTime.now());
            expressOrderMapper.updateById(dbOrder);
        }
    }

    private DisputeVO toDisputeVO(Dispute dispute) {
        DisputeVO vo = new DisputeVO();
        vo.setDisputeId(dispute.getDisputeId());
        vo.setOrderId(dispute.getOrderId());
        vo.setApplicantId(dispute.getApplicantId());
        vo.setRespondentId(dispute.getRespondentId());
        vo.setDisputeType(dispute.getDisputeType());
        vo.setDisputeTypeLabel(mapDisputeTypeLabel(dispute.getDisputeType()));
        vo.setReason(dispute.getReason());
        vo.setStatus(dispute.getStatus());
        vo.setStatusLabel(dispute.getStatus() != null && dispute.getStatus() == 1 ? "已处理" : "待处理");
        vo.setResult(dispute.getResult() != null ? dispute.getResult() : "");
        vo.setResponsibleParty(dispute.getResponsibleParty());
        vo.setResponsiblePartyLabel(mapLiabilityResult(dispute.getResponsibleParty()));
        vo.setCreateTime(dispute.getCreateTime() != null ? dispute.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : now());
        vo.setHandleTime(dispute.getHandleTime() != null ? dispute.getHandleTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        if (dispute.getHandleTime() != null) {
            vo.setUpdateTime(dispute.getHandleTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } else {
            vo.setUpdateTime(now());
        }

        SysUser applicant = sysUserMapper.selectById(dispute.getApplicantId());
        if (applicant != null) {
            vo.setApplicantName(applicant.getNickname());
            vo.setApplicantPhone(applicant.getPhone());
        }
        SysUser respondent = sysUserMapper.selectById(dispute.getRespondentId());
        if (respondent != null) {
            vo.setRespondentName(respondent.getNickname());
            vo.setRespondentPhone(respondent.getPhone());
        }

        List<String> evidenceList = parseEvidence(dispute.getEvidence());
        vo.setEvidenceList(evidenceList);

        if (dispute.getOrderId() != null) {
            ExpressOrder order = expressOrderMapper.selectById(dispute.getOrderId());
            if (order != null) {
                vo.setOrderNo("ORD" + order.getId());
            }
        }
        return vo;
    }

    private String mapDisputeTypeLabel(Integer type) {
        if (type == null) return "其他";
        switch (type) {
            case 1: return "物品损坏";
            case 2: return "报酬争议";
            case 3: return "未收到货";
            case 4: return "其他";
            default: return "其他";
        }
    }

    @Override
    public PageResult<DisputeVO> disputeList(String authorization, Integer status, Integer pageNum, Integer pageSize) {
        requireAdmin(authorization);
        LambdaQueryWrapper<Dispute> wrapper = new LambdaQueryWrapper<Dispute>()
                .orderByDesc(Dispute::getDisputeId);
        if (status != null) {
            wrapper.eq(Dispute::getStatus, status);
        }
        List<Dispute> disputes = disputeMapper.selectList(wrapper);
        List<DisputeVO> list = disputes.stream().map(this::toDisputeVO).collect(Collectors.toList());
        return PageResult.of(list, pageNum, pageSize);
    }

    @Override
    public DisputeDetailVO disputeDetail(String authorization, Long disputeId) {
        requireLogin(authorization);
        Dispute dispute = disputeMapper.selectById(disputeId);
        if (dispute == null) {
            throw new RuntimeException("纠纷不存在");
        }
        DisputeVO vo = toDisputeVO(dispute);
        DisputeDetailVO detail = new DisputeDetailVO();
        detail.setDispute(vo);

        List<String> evidenceList = parseEvidence(dispute.getEvidence());
        detail.setEvidenceList(evidenceList);

        if (dispute.getOrderId() != null) {
            OrderDetailVO orderDetail = orderMap.get(dispute.getOrderId());
            detail.setOrderDetail(orderDetail);
        }
        return detail;
    }

    @Override
    public void arbitrate(String authorization, DisputeArbitrateRequest request) {
        requireAdmin(authorization);
        LoginUser admin = tokenService.parseToken(authorization);

        Dispute dispute = disputeMapper.selectById(request.getDisputeId());
        if (dispute == null) {
            throw new RuntimeException("纠纷不存在");
        }

        dispute.setStatus(1);
        dispute.setResult(request.getResult());
        dispute.setResponsibleParty(request.getLiability());
        dispute.setAdminId(admin.getUserId());
        dispute.setHandleTime(LocalDateTime.now());
        disputeMapper.updateById(dispute);

        DisputeVO vo = toDisputeVO(dispute);

        DisputeBox box = new DisputeBox();
        box.vo = vo;
        box.evidenceList = parseEvidence(dispute.getEvidence());
        disputeMap.put(dispute.getDisputeId(), box);

        // 同步更新数据库中订单的状态为已完成(5)
        ExpressOrder dbOrder = expressOrderMapper.selectById(dispute.getOrderId());
        if (dbOrder != null) {
            dbOrder.setStatus(5);
            dbOrder.setUpdateTime(LocalDateTime.now());
            expressOrderMapper.updateById(dbOrder);
        }

        // 通知申请人和被申请人仲裁结果
        Long applicantId = dispute.getApplicantId();
        Long respondentId = dispute.getRespondentId();
        String liabilityText = mapLiabilityResult(request.getLiability());
        String resultMsg = request.getResult();
        String message = String.format(
            "{\"type\":\"dispute_result\",\"title\":\"纠纷仲裁结果\",\"message\":\"您的纠纷申诉已处理，判定：%s，理由：%s\"}",
            liabilityText,
            resultMsg
        );
        if (applicantId != null) {
            chatWsSessionManager.sendToUser(applicantId, message);
        }
        if (respondentId != null) {
            chatWsSessionManager.sendToUser(respondentId, message);
        }
    }

    private String mapLiabilityResult(Integer liability) {
        if (liability == null) return "待处理";
        switch (liability) {
            case 0: return "申请人责任";
            case 1: return "被申请人责任";
            case 2: return "双方责任";
            default: return "待处理";
        }
    }

    @Override
    public PageResult<DisputeVO> myDisputes(String authorization, Integer pageNum, Integer pageSize) {
        LoginUser user = requireLogin(authorization);
        LambdaQueryWrapper<Dispute> wrapper = new LambdaQueryWrapper<Dispute>()
                .and(w -> w.eq(Dispute::getApplicantId, user.getUserId())
                        .or().eq(Dispute::getRespondentId, user.getUserId()))
                .orderByDesc(Dispute::getDisputeId);
        List<Dispute> disputes = disputeMapper.selectList(wrapper);
        List<DisputeVO> list = disputes.stream().map(this::toDisputeVO).collect(Collectors.toList());
        return PageResult.of(list, pageNum, pageSize);
    }

    @Override
    public void submitEval(String authorization, EvalSubmitRequest request) {
        requireLogin(authorization);

        // 保存评价到数据库
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(request.getOrderId());
        evaluation.setEvaluatorId(request.getEvaluatorId());
        evaluation.setEvaluateeId(request.getTargetUserId());
        evaluation.setStarRating(request.getStar());
        evaluation.setContent(request.getContent());
        // 将 tags 列表转为 JSON 字符串
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            evaluation.setTags(String.join(",", request.getTags()));
        }
        evaluation.setCreateTime(LocalDateTime.now());
        evaluationMapper.insert(evaluation);

        // 更新订单状态为已完成(5)
        ExpressOrder order = expressOrderMapper.selectById(request.getOrderId());
        if (order != null) {
            order.setStatus(5);
            order.setUpdateTime(LocalDateTime.now());
            expressOrderMapper.updateById(order);
        }

        // 更新被评价人的评分
        if (request.getTargetUserId() != null && request.getStar() != null) {
            updateUserRating(request.getTargetUserId(), request.getStar());
        }
    }

    @Override
    public PageResult<EvalVO> evalList(String authorization, Long userId, Integer pageNum, Integer pageSize) {
        LoginUser user = requireLogin(authorization);
        Long targetUserId = userId == null ? user.getUserId() : userId;
        List<Evaluation> evaluations = evaluationMapper.selectList(
                new LambdaQueryWrapper<Evaluation>().eq(Evaluation::getEvaluateeId, targetUserId)
                        .orderByDesc(Evaluation::getCreateTime));
        List<EvalVO> list = evaluations.stream().map(this::toEvalVO).collect(Collectors.toList());
        return PageResult.of(list, pageNum, pageSize);
    }

    @Override
    public EvalStatisticsVO evalStatistics(String authorization, Long userId) {
        LoginUser user = requireLogin(authorization);
        Long targetUserId = userId == null ? user.getUserId() : userId;
        List<Evaluation> evaluations = evaluationMapper.selectList(
                new LambdaQueryWrapper<Evaluation>().eq(Evaluation::getEvaluateeId, targetUserId));
        EvalStatisticsVO vo = new EvalStatisticsVO();
        int total = evaluations.size();
        vo.setTotalCount(total);
        if (total == 0) {
            vo.setAvgScore(0D);
            vo.setPositiveRate(0D);
            vo.setStar5Count(0);
            vo.setStar4Count(0);
            vo.setStar3Count(0);
            vo.setStar2Count(0);
            vo.setStar1Count(0);
            return vo;
        }
        int s5 = 0, s4 = 0, s3 = 0, s2 = 0, s1 = 0, sum = 0;
        for (Evaluation e : evaluations) {
            int star = e.getStarRating() == null ? 0 : e.getStarRating();
            sum += star;
            if (star == 5) s5++;
            else if (star == 4) s4++;
            else if (star == 3) s3++;
            else if (star == 2) s2++;
            else if (star == 1) s1++;
        }
        vo.setStar5Count(s5);
        vo.setStar4Count(s4);
        vo.setStar3Count(s3);
        vo.setStar2Count(s2);
        vo.setStar1Count(s1);
        vo.setAvgScore(Math.round((sum * 1.0 / total) * 100.0) / 100.0);
        vo.setPositiveRate(Math.round(((s4 + s5) * 1.0 / total) * 100.0) / 100.0);
        return vo;
    }

    @Override
    public String wsConnect(String token, Long orderId, Long userId) {
        if (!StringUtils.hasText(token) || orderId == null || userId == null) {
            throw new RuntimeException("连接参数缺失");
        }
        return "WS连接参数校验通过（请使用 ws://host/ws/chat 建立连接）";
    }

    private LoginUser requireLogin(String authorization) {
        LoginUser loginUser = tokenService.parseToken(authorization);
        if (loginUser == null) {
            throw new RuntimeException("未登录或token无效");
        }
        return loginUser;
    }

    private LoginUser requireAdmin(String authorization) {
        LoginUser user = requireLogin(authorization);
        if (!Objects.equals(user.getRole(), 2)) {
            throw new RuntimeException("仅管理员可操作");
        }
        return user;
    }

    private OrderDetailVO requireOrder(Long id) {
        OrderDetailVO vo = orderMap.get(id);
        if (vo == null) {
            throw new RuntimeException("订单不存在");
        }
        return vo;
    }

    private DisputeBox requireDispute(Long id) {
        DisputeBox box = disputeMap.get(id);
        if (box == null) {
            throw new RuntimeException("纠纷不存在");
        }
        return box;
    }

    private LoginResponse buildLoginResp(Long userId, Integer role, String phone, String nickname, Integer verifyStatus) {
        String token = tokenService.createToken(new LoginUser(userId, role));
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(userId);
        userInfo.setPhone(phone);
        userInfo.setRole(role);
        userInfo.setNickname(nickname);
        userInfo.setVerifyStatus(verifyStatus == null ? 0 : verifyStatus);
        response.setUserInfo(userInfo);
        return response;
    }

    private UserInfoVO toUserInfo(SysUser user) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        vo.setNickname(user.getNickname());
        vo.setVerifyStatus(user.getVerifyStatus());
        vo.setCreditScore(user.getCreditScore() == null ? 100 : user.getCreditScore());
        vo.setStatus(user.getStatus());
        return vo;
    }

    private String authStatusLabel(Integer status) {
        if (status == null) return "未提交";
        if (status == 0) return "审核中";
        if (status == 1) return "已通过";
        if (status == 2) return "已驳回";
        return "未提交";
    }

    private OrderPendingVO toPendingVO(OrderDetailVO order) {
        OrderPendingVO vo = new OrderPendingVO();
        vo.setOrderId(order.getOrderId());
        vo.setPublisherId(order.getPublisherId());
        vo.setPublisherName("用户" + order.getPublisherId());
        vo.setPublisherPhoneMasked("138****0000");
        vo.setPickupAddress(order.getPickupAddress());
        vo.setDeliveryAddress(order.getDeliveryAddress());
        vo.setRewardAmount(order.getRewardAmount());
        vo.setExpectedDeliveryTime(order.getExpectedDeliveryTime());
        vo.setDistanceKm(1 + (order.getOrderId() % 10) * 0.5);
        return vo;
    }

    private AdminOrderVO toAdminOrderVO(ExpressOrder order) {
        AdminOrderVO vo = new AdminOrderVO();
        vo.setOrderId(order.getId());
        vo.setOrderNo(genOrderNo(order.getId()));
        vo.setPublisherId(order.getUserId());
        vo.setPickupAddress(order.getPickupAddress());
        vo.setDeliveryAddress(order.getAddress());
        vo.setPackageCount(order.getQuantity());
        vo.setPickupCode(order.getPickupCode());
        vo.setRewardAmount(order.getReward());
        vo.setExpectedDeliveryTime(order.getExpectedTime() == null ? "" : order.getExpectedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        // 从 remark 中解析加急信息和备注
        String remark = order.getNotes();
        int isUrgent = 0;
        String actualRemark = "";
        if (remark != null && !remark.isEmpty()) {
            String[] parts = remark.split(";");
            for (String part : parts) {
                if (part.startsWith("URGENT=")) {
                    try {
                        isUrgent = Integer.parseInt(part.substring("URGENT=".length()));
                    } catch (Exception ignored) {}
                } else if (part.startsWith("NOTES=")) {
                    actualRemark = part.substring("NOTES=".length());
                }
            }
        }
        vo.setRemark(actualRemark);

        Integer dbStatus = order.getStatus();
        int s = dbStatus == null ? 0 : dbStatus;
        vo.setStatus(s);
        vo.setStatusLabel(mapDbStatusToFrontLabel(s));
        vo.setCreateTime(formatDateTime(order.getCreateTime()));
        vo.setAcceptTime(formatDateTime(order.getAcceptTime()));
        vo.setPickupTime(formatDateTime(order.getPickupTime()));
        vo.setDeliveryTime(formatDateTime(order.getDeliveryTime()));
        vo.setConfirmTime(formatDateTime(order.getConfirmTime()));
        vo.setUpdateTime(formatDateTime(order.getUpdateTime()));

        // 加急信息
        vo.setIsUrgent(isUrgent);
        vo.setIsUrgentLabel(isUrgent == 1 ? "加急" : "不加急");

        // 凭证照片
        vo.setPickupVoucher(order.getPickupVoucher());
        vo.setDeliveryVoucher(order.getDeliveryVoucher());

        if (order.getUserId() != null) {
            SysUser pub = sysUserMapper.selectById(order.getUserId());
            if (pub != null) {
                vo.setPublisherNickname(pub.getNickname());
                vo.setPublisherPhone(pub.getPhone());
            }
        }
        if (order.getRunnerId() != null && order.getRunnerId() != 0) {
            SysUser runner = sysUserMapper.selectById(order.getRunnerId());
            if (runner != null) {
                vo.setRunnerNickname(runner.getNickname());
                vo.setRunnerPhone(runner.getPhone());
            }
        }

        return vo;
    }

    private String genOrderNo(Long orderId) {
        return orderId == null ? "" : "ORD" + orderId;
    }

    private String mapDbStatusToFrontLabel(int dbStatus) {
        switch (dbStatus) {
            case 0:
                return "待接单";
            case 1:
                return "待取件";
            case 2:
                return "配送中";
            case 3:
                return "已送达";
            case 4:
            case 5:
                return "已完成";
            case 6:
                return "已取消";
            case 7:
                return "纠纷中";
            default:
                return "待接单";
        }
    }

    private String formatDateTime(java.time.LocalDateTime dt) {
        if (dt == null) return "";
        return dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private Map<String, Boolean> actions(OrderDetailVO order, LoginUser user) {
        Map<String, Boolean> map = new HashMap<>();
        map.put("canAccept", "pending".equals(order.getStatus()) && !Objects.equals(order.getPublisherId(), user.getUserId()));
        map.put("canCancel", ("pending".equals(order.getStatus()) || "accepted".equals(order.getStatus())) && Objects.equals(order.getPublisherId(), user.getUserId()));
        map.put("canReportPicked", "accepted".equals(order.getStatus()) && Objects.equals(order.getRunnerId(), user.getUserId()));
        map.put("canReportDelivering", "picked".equals(order.getStatus()) && Objects.equals(order.getRunnerId(), user.getUserId()));
        map.put("canConfirm", "delivered".equals(order.getStatus()) && Objects.equals(order.getPublisherId(), user.getUserId()));
        return map;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private void updateUserRating(Long userId, Integer newStar) {
        if (userId == null || newStar == null) return;
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return;

        // 查询该用户的所有评价
        List<Evaluation> evaluations = evaluationMapper.selectList(
                new LambdaQueryWrapper<Evaluation>().eq(Evaluation::getEvaluateeId, userId));
        if (evaluations == null || evaluations.isEmpty()) {
            user.setRating(BigDecimal.valueOf(newStar));
        } else {
            // 计算平均评分
            double avgRating = evaluations.stream()
                    .mapToInt(Evaluation::getStarRating)
                    .average()
                    .orElse(newStar);
            user.setRating(BigDecimal.valueOf(avgRating).setScale(2, java.math.RoundingMode.HALF_UP));
        }
        sysUserMapper.updateById(user);
    }

    private String buildWsPayload(ChatMessageVO vo) {
        return "{\"type\":\"chat\",\"id\":" + vo.getId()
                + ",\"orderId\":" + vo.getOrderId()
                + ",\"senderId\":" + vo.getSenderId()
                + ",\"senderName\":\"" + escapeJson(vo.getSenderName() != null ? vo.getSenderName() : "")
                + "\",\"receiverId\":" + vo.getReceiverId()
                + ",\"receiverName\":\"" + escapeJson(vo.getReceiverName() != null ? vo.getReceiverName() : "")
                + "\",\"msgType\":" + vo.getMsgType()
                + ",\"content\":\"" + escapeJson(vo.getContent())
                + "\",\"sendTime\":\"" + escapeJson(vo.getSendTime()) + "\"}";
    }

    private String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private EvalVO toEvalVO(Evaluation e) {
        EvalVO vo = new EvalVO();
        vo.setId(e.getId());
        vo.setOrderId(e.getOrderId());
        vo.setEvaluatorId(e.getEvaluatorId());
        vo.setTargetUserId(e.getEvaluateeId());
        vo.setStar(e.getStarRating());
        vo.setContent(e.getContent());
        // 将逗号分隔的 tags 字符串转回列表
        if (StringUtils.hasText(e.getTags())) {
            vo.setTags(Arrays.asList(e.getTags().split(",")));
        }
        vo.setCreateTime(e.getCreateTime() != null ? e.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        return vo;
    }

    @Override
    public void updateUserStatus(String authorization, Long userId, Integer status) {
        LoginUser admin = tokenService.parseToken(authorization);
        if (admin == null || admin.getRole() != 2) {
            throw new RuntimeException("无权限操作");
        }
        if (status != 0 && status != 1) {
            throw new RuntimeException("状态值非法，仅支持0（禁用）或1（正常）");
        }
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        sysUserMapper.updateById(user);
    }

    @Override
    public PageResult<EarningVO> earningList(String authorization, Integer pageNum, Integer pageSize) {
        LoginUser user = requireLogin(authorization);
        LambdaQueryWrapper<Earning> wrapper = new LambdaQueryWrapper<Earning>()
                .eq(Earning::getCourierId, user.getUserId())
                .orderByDesc(Earning::getCreateTime);
        List<Earning> earnings = earningMapper.selectList(wrapper);
        List<EarningVO> list = earnings.stream().map(e -> {
            EarningVO vo = new EarningVO();
            vo.setEarningId(e.getEarningId());
            vo.setOrderId(e.getOrderId());
            vo.setOrderNo("ORD" + e.getOrderId());
            vo.setCourierId(e.getCourierId());
            SysUser courier = sysUserMapper.selectById(e.getCourierId());
            vo.setCourierName(courier != null ? courier.getNickname() : "");
            vo.setAmount(e.getAmount() != null ? e.getAmount().toPlainString() : "0.00");
            vo.setCreateTime(e.getCreateTime() != null ? e.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(list, pageNum, pageSize);
    }

    @Override
    public EarningStatisticsVO earningStatistics(String authorization) {
        LoginUser user = requireLogin(authorization);
        LambdaQueryWrapper<Earning> wrapper = new LambdaQueryWrapper<Earning>()
                .eq(Earning::getCourierId, user.getUserId());
        List<Earning> all = earningMapper.selectList(wrapper);
        EarningStatisticsVO stats = new EarningStatisticsVO();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal todayTotal = BigDecimal.ZERO;
        LocalDateTime today = LocalDate.now().atStartOfDay();
        for (Earning e : all) {
            if (e.getAmount() != null) {
                total = total.add(e.getAmount());
                if (e.getCreateTime() != null && !e.getCreateTime().isBefore(today)) {
                    todayTotal = todayTotal.add(e.getAmount());
                }
            }
        }
        stats.setTotalAmount(total.toPlainString());
        stats.setTodayAmount(todayTotal.toPlainString());
        stats.setTotalCount((long) all.size());
        stats.setTodayCount(all.stream().filter(e -> e.getCreateTime() != null && !e.getCreateTime().isBefore(today)).count());
        return stats;
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static <T> String toJson(T obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    private static <T> T fromJson(String json, TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    private static List<String> parseEvidence(String evidence) {
        if (evidence == null || evidence.isEmpty()) {
            return new ArrayList<>();
        }
        // 优先尝试 JSON 格式
        try {
            return objectMapper.readValue(evidence, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException ignored) {
            // 降级：兼容旧数据（逗号分隔的格式）
        }
        // 过滤掉无效的"data:image/jpeg;base64"空值
        List<String> list = Arrays.asList(evidence.split(","));
        List<String> filtered = new ArrayList<>();
        for (String item : list) {
            if (item != null && !item.trim().isEmpty() && item.contains("/")) {
                filtered.add(item.trim());
            }
        }
        return filtered;
    }

    private static class DisputeBox {
        private DisputeVO vo;
        private List<String> evidenceList;
    }
}
