package com.campus.express.domain.vo.ext;

import lombok.Data;

import java.util.List;

@Data
public class DisputeVO {
    private Long disputeId;
    private Long orderId;
    private String orderNo;
    private Long applicantId;
    private String applicantName;
    private String applicantPhone;
    private Long respondentId;
    private String respondentName;
    private String respondentPhone;
    private Integer disputeType;
    private String disputeTypeLabel;
    private String reason;
    private Integer status;
    private String statusLabel;
    private String result;
    private Integer responsibleParty;
    private String responsiblePartyLabel;
    private List<String> evidenceList;
    private String createTime;
    private String handleTime;
    private String updateTime;
}
