package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class DashboardOverview {
    private Long totalUsers;
    private Long pendingAuthCount;
    private Long totalOrders;
    private Long todayOrders;
}
