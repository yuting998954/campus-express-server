package com.campus.express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.express.common.PageResult;
import com.campus.express.domain.dto.order.CreateOrderRequest;
import com.campus.express.domain.dto.order.OrderHallQuery;
import com.campus.express.domain.dto.order.ProgressUpdateRequest;
import com.campus.express.domain.entity.ExpressOrder;
import com.campus.express.domain.entity.SysUser;
import com.campus.express.domain.vo.OrderVO;
import com.campus.express.mapper.ExpressOrderMapper;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.security.LoginUser;
import com.campus.express.security.TokenService;
import com.campus.express.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ExpressOrderMapper expressOrderMapper;
    private final TokenService tokenService;
    private final SysUserMapper sysUserMapper;

    @Override
    public OrderVO createOrder(String authorization, CreateOrderRequest request) {
        LoginUser loginUser = requireLogin(authorization);
        if (!Objects.equals(loginUser.getRole(), 0)) {
            throw new RuntimeException("仅普通用户可发布订单");
        }

        ExpressOrder order = new ExpressOrder();
        order.setUserId(loginUser.getUserId());
        order.setPickupCode(request.getPickupCode());
        order.setQuantity(request.getQuantity());
        order.setPickupAddress(request.getAddress());
        order.setAddress(request.getAddress());
        order.setExpectedTime(parseExpectedTime(request.getExpectedTime()));

        BigDecimal urgentFee = Boolean.TRUE.equals(request.getUrgent()) ? new BigDecimal("5.00") : BigDecimal.ZERO;
        BigDecimal totalReward = request.getReward().add(urgentFee);
        order.setReward(totalReward);
        order.setNotes(buildRemark(request.getWeightType(), Boolean.TRUE.equals(request.getUrgent()), request.getNotes()));
        order.setStatus(0); // 0-待接单
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        expressOrderMapper.insert(order);

        return toVO(order);
    }

    private LocalDateTime parseExpectedTime(String raw) {
        if (raw == null) {
            throw new RuntimeException("期望送达时间不能为空");
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            throw new RuntimeException("期望送达时间不能为空");
        }

        // 1) yyyy-MM-dd HH:mm:ss / yyyy-MM-dd'T'HH:mm:ss
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ignored) {
        }

        // 2) 今天 18:00 / 明天 10:00 / 后天 09:30
        // 支持：中文日期词 + 空格 + HH:mm
        String[] parts = s.split("\\s+");
        if (parts.length == 2) {
            String dayKey = parts[0];
            String timePart = parts[1];
            int offsetDays;
            if ("今天".equals(dayKey)) {
                offsetDays = 0;
            } else if ("明天".equals(dayKey)) {
                offsetDays = 1;
            } else if ("后天".equals(dayKey)) {
                offsetDays = 2;
            } else {
                offsetDays = -1;
            }
            if (offsetDays >= 0) {
                LocalTime lt = LocalTime.parse(timePart, DateTimeFormatter.ofPattern("H:mm"));
                return LocalDateTime.now().plusDays(offsetDays).withHour(lt.getHour()).withMinute(lt.getMinute()).withSecond(0).withNano(0);
            }
        }

        throw new RuntimeException("期望送达时间格式不支持: " + raw);
    }

    @Override
    public List<OrderVO> hall(OrderHallQuery query) {
        LambdaQueryWrapper<ExpressOrder> wrapper = new LambdaQueryWrapper<ExpressOrder>()
                .eq(ExpressOrder::getStatus, 0); // 0-待接单
        if (query != null) {
            if (StringUtils.hasText(query.getKeyword())) {
                wrapper.and(w -> w.like(ExpressOrder::getAddress, query.getKeyword())
                        .or()
                        .like(ExpressOrder::getPickupAddress, query.getKeyword())
                        .or()
                        .like(ExpressOrder::getNotes, query.getKeyword()));
            }
        }
        wrapper.orderByDesc(ExpressOrder::getCreateTime);
        List<OrderVO> list = expressOrderMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        // urgent / weightType 过滤放在内存层完成（表中没有专门字段，使用 remark 编码）
        if (query != null) {
            if (query.getUrgent() != null) {
                list = list.stream().filter(o -> Objects.equals(o.getIsUrgent(), query.getUrgent())).collect(Collectors.toList());
            }
            if (StringUtils.hasText(query.getWeightType())) {
                list = list.stream().filter(o -> Objects.equals(o.getWeightValue(), query.getWeightType())).collect(Collectors.toList());
            }
        }
        return list;
    }

    @Override
    public void acceptOrder(String authorization, Long orderId) {
        LoginUser loginUser = requireLogin(authorization);
        if (!Objects.equals(loginUser.getRole(), 1)) {
            throw new RuntimeException("仅代取员可接单");
        }
        ExpressOrder order = requireOrder(orderId);
        if (order.getStatus() == null || order.getStatus() != 0) { // 0-待接单
            throw new RuntimeException("当前订单不可接单");
        }
        order.setRunnerId(loginUser.getUserId());
        order.setStatus(1); // 1-待取件
        order.setAcceptTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        expressOrderMapper.updateById(order);
    }
    //我的订单
    @Override
    public PageResult<OrderVO> myOrders(String authorization, String role, String status) {
        LoginUser loginUser = requireLogin(authorization);
        int queryRole;
        if (StringUtils.hasText(role)) {
            try {
                queryRole = Integer.parseInt(role.trim());
            } catch (NumberFormatException e) {
                queryRole = loginUser.getRole();
            }
        } else {
            queryRole = loginUser.getRole();
        }
        LambdaQueryWrapper<ExpressOrder> wrapper = new LambdaQueryWrapper<>();
        if (queryRole == 1) {
            wrapper.eq(ExpressOrder::getRunnerId, loginUser.getUserId());
        } else {
            wrapper.eq(ExpressOrder::getUserId, loginUser.getUserId());
        }
        if (StringUtils.hasText(status)) {
            List<Integer> dbStatusList = mapStatusToDb(status);
            if (dbStatusList.isEmpty()) {
                // 不支持的状态直接返回空
                return PageResult.ofAll(java.util.Collections.emptyList());
            }
            wrapper.in(ExpressOrder::getStatus, dbStatusList);
        }
        wrapper.orderByDesc(ExpressOrder::getCreateTime);
        List<OrderVO> list = expressOrderMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.ofAll(list);
    }

    @Override
    public OrderVO detail(String authorization, Long orderId) {
        requireLogin(authorization);
        return toVO(requireOrder(orderId));
    }

    @Override
    public void cancel(String authorization, Long orderId) {
        LoginUser loginUser = requireLogin(authorization);
        ExpressOrder order = requireOrder(orderId);
        if (!loginUser.getUserId().equals(order.getUserId())) {
            throw new RuntimeException("仅下单用户可取消订单");
        }
        if (order.getStatus() == null || !(order.getStatus() == 0 || order.getStatus() == 1)) {
            throw new RuntimeException("当前状态不可取消");
        }
        order.setStatus(6); // 6-已取消
        order.setUpdateTime(LocalDateTime.now());
        expressOrderMapper.updateById(order);
    }

    @Override
    public void reportProgress(String authorization, ProgressUpdateRequest request) {
        LoginUser loginUser = requireLogin(authorization);
        if (!Objects.equals(loginUser.getRole(), 1)) {
            throw new RuntimeException("仅代取员可上报进度");
        }
        ExpressOrder order = requireOrder(request.getOrderId());
        if (!Objects.equals(order.getRunnerId(), loginUser.getUserId())) {
            throw new RuntimeException("仅承接人可上报进度");
        }

        String progressStatus = request.getProgressStatus();

        if ("picked".equals(progressStatus)) {
            // 取件完成：1-待取件 -> 2-配送中
            if (order.getStatus() == null || order.getStatus() != 1) {
                throw new RuntimeException("当前订单状态不可上报取件完成");
            }
            order.setStatus(2);
            order.setPickupTime(LocalDateTime.now());
            if (StringUtils.hasText(request.getProofImagePath())) {
                order.setPickupVoucher(request.getProofImagePath());
            }
        } else if ("shipping".equals(progressStatus)) {
            // 配送中：2-配送中（状态不变，但可更新凭证）
            if (order.getStatus() == null || order.getStatus() != 2) {
                throw new RuntimeException("当前订单状态不可上报配送中");
            }
            // 状态保持2不变，可以更新凭证
        } else if ("delivered".equals(progressStatus)) {
            // 送达完成：2/3 -> 3-已送达
            if (order.getStatus() == null || (order.getStatus() != 2 && order.getStatus() != 3)) {
                throw new RuntimeException("当前订单状态不可上报送达完成");
            }
            order.setStatus(3);
            order.setDeliveryTime(LocalDateTime.now());
            if (StringUtils.hasText(request.getProofImagePath())) {
                order.setDeliveryVoucher(request.getProofImagePath());
            }
        } else {
            throw new RuntimeException("不支持的进度状态：" + progressStatus);
        }
        order.setUpdateTime(LocalDateTime.now());
        expressOrderMapper.updateById(order);
    }

    private LoginUser requireLogin(String authorization) {
        LoginUser loginUser = tokenService.parseToken(authorization);
        if (loginUser == null) {
            throw new RuntimeException("未登录或token无效");
        }
        return loginUser;
    }

    private ExpressOrder requireOrder(Long orderId) {
        ExpressOrder order = expressOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    private String genOrderNo(Long orderId) {
        return orderId == null ? "" : "ORD" + orderId;
    }

    private static class RemarkParts {
        private String weightValue = "light";
        private int urgentFlag = 0; // 0/1
        private String notes = "";
    }

    private String buildRemark(String weightType, boolean urgent, String notes) {
        String wt = (weightType == null ? "light" : weightType).trim();
        String note = notes == null ? "" : notes.trim();
        int urgentFlag = urgent ? 1 : 0;
        // 编码：WT=light/medium/heavy;URGENT=0/1;NOTES=xxx
        return "WT=" + wt + ";URGENT=" + urgentFlag + ";NOTES=" + note;
    }

    private RemarkParts parseRemark(String remark) {
        RemarkParts parts = new RemarkParts();
        if (remark == null) {
            return parts;
        }
        String r = remark.trim();
        if (r.isEmpty()) {
            return parts;
        }
        String[] segs = r.split(";");
        for (String seg : segs) {
            if (seg.startsWith("WT=")) {
                parts.weightValue = seg.substring(3);
            } else if (seg.startsWith("URGENT=")) {
                try {
                    parts.urgentFlag = Integer.parseInt(seg.substring("URGENT=".length()));
                } catch (Exception ignored) {
                }
            } else if (seg.startsWith("NOTES=")) {
                parts.notes = seg.substring("NOTES=".length());
            }
        }
        return parts;
    }

    private String mapWeightLabel(String weightValue) {
        if (weightValue == null) return "轻件";
        switch (weightValue) {
            case "light":
                return "轻件";
            case "medium":
                return "中件";
            case "heavy":
                return "重件";
            default:
                return "轻件";
        }
    }

    private String formatExpectedTime(LocalDateTime dt) {
        if (dt == null) return "";
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("H:mm");
        LocalDate today = now.toLocalDate();
        if (dt.toLocalDate().equals(today)) {
            return "今天 " + dt.toLocalTime().format(tf);
        }
        if (dt.toLocalDate().equals(today.plusDays(1))) {
            return "明天 " + dt.toLocalTime().format(tf);
        }
        if (dt.toLocalDate().equals(today.plusDays(2))) {
            return "后天 " + dt.toLocalTime().format(tf);
        }
        return dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private String formatDateTime(LocalDateTime dt) {
        if (dt == null) return "";
        return dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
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

    private List<Integer> mapStatusToDb(String statusValue) {
        if (!StringUtils.hasText(statusValue)) {
            return java.util.Collections.emptyList();
        }
        String trimmed = statusValue.trim();
        // 支持逗号分隔的多状态，如 "4,5"
        if (trimmed.contains(",")) {
            List<Integer> result = new java.util.ArrayList<>();
            for (String part : trimmed.split(",")) {
                result.addAll(mapStatusToDb(part.trim()));
            }
            return result;
        }
        // 支持纯数字字符串 0-7
        try {
            int num = Integer.parseInt(trimmed);
            if (num >= 0 && num <= 7) {
                return java.util.Collections.singletonList(num);
            }
        } catch (NumberFormatException ignored) {
        }
        // 支持中文标签
        switch (trimmed) {
            case "待接单":
                return java.util.Collections.singletonList(0);
            case "待取件":
                return java.util.Collections.singletonList(1);
            case "配送中":
                return java.util.Collections.singletonList(2);
            case "已送达":
                return java.util.Collections.singletonList(3);
            case "已完成":
                return java.util.Arrays.asList(4, 5);
            case "已取消":
                return java.util.Collections.singletonList(6);
            case "纠纷中":
                return java.util.Collections.singletonList(7);
            default:
                return java.util.Collections.emptyList();
        }
    }

    private OrderVO toVO(ExpressOrder order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(genOrderNo(order.getId()));

        vo.setPickupCode(order.getPickupCode());
        vo.setQuantity(order.getQuantity());

        RemarkParts parts = parseRemark(order.getNotes());
        vo.setWeightValue(parts.weightValue);
        vo.setWeightLabel(mapWeightLabel(parts.weightValue));

        vo.setAddress(order.getAddress());
        vo.setExpectedTime(formatExpectedTime(order.getExpectedTime()));
        vo.setNotes(parts.notes);

        int urgentFlag = parts.urgentFlag;
        vo.setIsUrgent(urgentFlag == 1);
        BigDecimal urgentFee = urgentFlag == 1 ? new BigDecimal("5.00") : BigDecimal.ZERO;
        vo.setUrgentFee(urgentFee);

        BigDecimal totalReward = order.getReward() == null ? BigDecimal.ZERO : order.getReward();
        BigDecimal baseReward = totalReward.subtract(urgentFee);
        if (baseReward.compareTo(BigDecimal.ZERO) < 0) {
            baseReward = BigDecimal.ZERO;
        }
        vo.setReward(baseReward);
        vo.setTotalReward(totalReward);

        Integer dbStatus = order.getStatus();
        int s = dbStatus == null ? 0 : dbStatus;
        vo.setStatus(s);
        vo.setStatusLabel(mapDbStatusToFrontLabel(s));
        vo.setCreateTime(formatDateTime(order.getCreateTime()));

        // 填充跑腿人信息
        if (order.getRunnerId() != null) {
            vo.setRunnerId(order.getRunnerId());
            SysUser runner = sysUserMapper.selectById(order.getRunnerId());
            if (runner != null) {
                vo.setRunnerName(runner.getNickname());
                vo.setRunnerPhone(runner.getPhone());
                vo.setRunnerAvatar(runner.getAvatar());
                vo.setRunnerRating(runner.getRating() != null ? runner.getRating().doubleValue() : null);
            }
        }

        // 填充发布者信息
        if (order.getUserId() != null) {
            vo.setPublisherId(order.getUserId());
            SysUser publisher = sysUserMapper.selectById(order.getUserId());
            if (publisher != null) {
                vo.setPublisherName(publisher.getNickname());
                vo.setPublisherPhone(publisher.getPhone());
            }
        }

        // 填充凭证照片
        vo.setPickupPhoto(order.getPickupVoucher());
        vo.setDeliveryPhoto(order.getDeliveryVoucher());

        return vo;
    }
}
