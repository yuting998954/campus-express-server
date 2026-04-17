package com.campus.express.domain.vo.ext;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EarningStatisticsVO {
    private String totalAmount;
    private String todayAmount;
    private Long totalCount;
    private Long todayCount;
}
