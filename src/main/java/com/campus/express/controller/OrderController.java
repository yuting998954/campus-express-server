package com.campus.express.controller;

import com.campus.express.common.Result;
import com.campus.express.domain.dto.order.CreateOrderRequest;
import com.campus.express.domain.dto.order.OrderHallQuery;
import com.campus.express.domain.vo.OrderVO;
import com.campus.express.service.OrderService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/createOrder")
    public Result<OrderVO> create(@RequestHeader("Authorization") String authorization,
                                  @Valid @RequestBody CreateOrderRequest request) {
        return Result.ok(orderService.createOrder(authorization, request));
    }

    @GetMapping("/hall")
    public Result<List<OrderVO>> hall(OrderHallQuery query) {
        return Result.ok(orderService.hall(query));
    }

    @PostMapping("/{orderId}/accept")
    public Result<Void> accept(@RequestHeader("Authorization") String authorization,
                               @PathVariable Long orderId) {
        orderService.acceptOrder(authorization, orderId);
        return Result.ok(null);
    }

    @GetMapping("/my")
    public Result<List<OrderVO>> my(@RequestHeader("Authorization") String authorization,
                                    @RequestParam(required = false) String role,
                                    @RequestParam(required = false) String status) {
        return Result.ok(orderService.myOrders(authorization, role, status));
    }

    @GetMapping("/{orderId}")
    public Result<OrderVO> detail(@RequestHeader("Authorization") String authorization,
                                  @PathVariable Long orderId) {
        return Result.ok(orderService.detail(authorization, orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public Result<Void> cancel(@RequestHeader("Authorization") String authorization,
                               @PathVariable Long orderId) {
        orderService.cancel(authorization, orderId);
        return Result.ok(null);
    }
}
