package com.campus.express.domain.vo.ext;

import lombok.Data;

import java.util.List;

@Data
public class DisputeDetailVO {
    private DisputeVO dispute;
    private OrderDetailVO orderDetail;
    private List<String> evidenceList;
}
