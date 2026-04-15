package com.campus.express.domain.dto.admin;

import lombok.Data;

@Data
public class AdminOrderQuery {
    private Integer status;
    private Long publisherId;//发布者
    private Long runnerId;//代取人
    private String keyword;//订单号或发布者昵称
    private Integer pageNum;
    private Integer pageSize;
}
