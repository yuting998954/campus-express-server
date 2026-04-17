package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class EarningVO {
    private Long earningId;
    private Long orderId;
    private String orderNo;
    private Long courierId;
    private String courierName;
    private String amount;
    private String createTime;
}
