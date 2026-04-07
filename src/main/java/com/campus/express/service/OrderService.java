package com.campus.express.service;

import com.campus.express.domain.dto.order.CreateOrderRequest;
import com.campus.express.domain.dto.order.OrderHallQuery;
import com.campus.express.domain.vo.OrderVO;

import java.util.List;

public interface OrderService {
    OrderVO createOrder(String authorization, CreateOrderRequest request);

    List<OrderVO> hall(OrderHallQuery query);

    void acceptOrder(String authorization, Long orderId);

    List<OrderVO> myOrders(String authorization, String role, String status);

    OrderVO detail(String authorization, Long orderId);

    void cancel(String authorization, Long orderId);
}
