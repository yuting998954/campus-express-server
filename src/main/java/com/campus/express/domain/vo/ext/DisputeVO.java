package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class DisputeVO {
    private Long disputeId;
    private Long orderId;
    private Long applicantId;
    private Long respondentId;
    private String disputeType;
    private String reason;
    private Integer status;
    private String result;
    private String createTime;
    private String updateTime;
}
