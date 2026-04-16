package com.campus.express.service;

import com.campus.express.common.PageResult;
import com.campus.express.domain.dto.order.CreateOrderRequest;
import com.campus.express.domain.dto.order.OrderHallQuery;
import com.campus.express.domain.dto.order.ProgressUpdateRequest;
import com.campus.express.domain.vo.OrderVO;

import java.util.List;

public interface OrderService {
    /**
     * 发布订单。
     */
    OrderVO createOrder(String authorization, CreateOrderRequest request);

    /**
     * 查询订单大厅（待接单）列表。
     */
    List<OrderVO> hall(OrderHallQuery query);

    /**
     * 代取员承接订单。
     */
    void acceptOrder(String authorization, Long orderId);

    /**
     * 查询当前用户相关订单列表。
     */
    PageResult<OrderVO> myOrders(String authorization, String role, String status);

    /**
     * 获取订单详情。
     */
    OrderVO detail(String authorization, Long orderId);

    /**
     * 取消订单。
     */
    void cancel(String authorization, Long orderId);

    /**
     * 代取员上报订单进度。
     * @param authorization 认证信息
     * @param request 进度上报请求
     */
    void reportProgress(String authorization, ProgressUpdateRequest request);
}
