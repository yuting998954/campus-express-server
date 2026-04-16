package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.domain.dto.admin.AdminOrderQuery;
import com.campus.express.domain.dto.order.CreateOrderRequest;
import com.campus.express.domain.dto.order.OrderHallQuery;
import com.campus.express.domain.dto.order.ProgressUpdateRequest;
import com.campus.express.domain.dto.ext.CancelOrderRequest;
import com.campus.express.domain.dto.ext.OrderStatusUpdateRequest;
import com.campus.express.domain.dto.ext.PublishOrderRequest;
import com.campus.express.domain.vo.admin.AdminOrderVO;
import com.campus.express.domain.vo.ext.OrderDetailVO;
import com.campus.express.domain.vo.ext.OrderPendingVO;
import com.campus.express.domain.vo.OrderVO;
import com.campus.express.service.ExtBizService;
import com.campus.express.service.OrderService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final ExtBizService extBizService;

    /**
     * 发布订单接口。
     */
    @PostMapping("/api/orders/createOrder")
    public Result<OrderVO> create(@RequestHeader("Authorization") String authorization,
                                  @Valid @RequestBody CreateOrderRequest request) {
        return Result.ok(orderService.createOrder(authorization, request));
    }

    /**
     * 查询订单大厅列表（待接单）。
     */
    @GetMapping("/api/orders/hall")
    public Result<List<OrderVO>> hall(OrderHallQuery query) {
        return Result.ok(orderService.hall(query));
    }

    /**
     * 代取员接单接口。
     */
    @PostMapping("/api/orders/{orderId}/accept")
    public Result<Void> accept(@RequestHeader("Authorization") String authorization,
                               @PathVariable Long orderId) {
        orderService.acceptOrder(authorization, orderId);
        return Result.ok(null);
    }

    /**
     * 查询当前登录用户订单列表。
     */
    @GetMapping("/api/orders/my")
    public Result<PageResult<OrderVO>> my(@RequestHeader("Authorization") String authorization,
                                    @RequestParam(required = false) String role,
                                    @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.myOrders(authorization, role, status == null ? null : String.valueOf(status)));
    }

    /**
     * 查询订单详情。
     */
    @GetMapping("/api/orders/{orderId}")
    public Result<OrderVO> detail(@RequestHeader("Authorization") String authorization,
                                  @PathVariable Long orderId) {
        return Result.ok(orderService.detail(authorization, orderId));
    }

    /**
     * 取消订单接口。
     */
    @PostMapping("/api/orders/{orderId}/cancel")
    public Result<Void> cancel(@RequestHeader("Authorization") String authorization,
                               @PathVariable Long orderId) {
        orderService.cancel(authorization, orderId);
        return Result.ok(null);
    }

    /**
     * 代取员上报订单进度。
     * @param authorization 认证信息
     * @param request 进度上报请求
     */
    @PutMapping("/api/orders/progress")
    public Result<Void> reportProgress(@RequestHeader("Authorization") String authorization,
                                        @Valid @RequestBody ProgressUpdateRequest request) {
        orderService.reportProgress(authorization, request);
        return Result.ok(null);
    }

    /**
     * 发布代取订单。
     */
    @PostMapping("/api/order/publishOrder")
    public Result<OrderDetailVO> publishOrder(@RequestHeader("Authorization") String authorization,
                                              @Valid @RequestBody PublishOrderRequest request) {
        return Result.ok(extBizService.publishOrder(authorization, request));
    }

    /**
     * 分页查询待接单列表。
     */
    @GetMapping("/api/order/pending")
    public Result<PageResult<OrderPendingVO>> pending(@RequestHeader("Authorization") String authorization,
                                                       @RequestParam(required = false) String sortBy,
                                                       @RequestParam(required = false) String order,
                                                       @RequestParam(required = false) Integer pageNum,
                                                       @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.pendingOrders(authorization, sortBy, order, pageNum, pageSize));
    }

    /**
     * 发布者取消订单。
     */
    @PutMapping("/api/order/cancel")
    public Result<Void> cancelOrder(@RequestHeader("Authorization") String authorization,
                                    @Valid @RequestBody CancelOrderRequest request) {
        extBizService.cancelOrder(authorization, request);
        return Result.ok(null);
    }

    /**
     * 查询订单详情。
     */
    @GetMapping("/api/order/detail")
    public Result<OrderDetailVO> orderDetail(@RequestHeader("Authorization") String authorization,
                                             @RequestParam Long orderId) {
        return Result.ok(extBizService.orderDetail(authorization, orderId));
    }

    /**
     * 更新订单进度状态。
     */
    @PutMapping("/api/order/status")
    public Result<Void> status(@RequestHeader("Authorization") String authorization,
                               @Valid @RequestBody OrderStatusUpdateRequest request) {
        extBizService.updateOrderStatus(authorization, request);
        return Result.ok(null);
    }

    /**
     * 发布者确认收货。
     */
    @PutMapping("/api/order/confirm")
    public Result<Void> confirm(@RequestHeader("Authorization") String authorization,
                                @RequestParam Long orderId) {
        extBizService.confirmOrder(authorization, orderId);
        return Result.ok(null);
    }

    /**
     * 管理员分页查询订单列表。
     */
    @GetMapping("/api/admin/order/list")
    public Result<PageResult<AdminOrderVO>> adminOrderList(@RequestHeader("Authorization") String authorization,
                                                            AdminOrderQuery query) {
        return Result.ok(extBizService.adminOrderList(authorization, query));
    }
}
