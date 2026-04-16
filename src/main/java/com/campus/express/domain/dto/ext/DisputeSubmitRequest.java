package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class DisputeSubmitRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    @NotNull(message = "申请人ID不能为空")
    private Long applicantId;
    @NotNull(message = "被申请人ID不能为空")
    private Long respondentId;
    @NotNull(message = "纠纷类型不能为空")
    private Integer disputeType;
    @NotBlank(message = "申诉理由不能为空")
    private String reason;
    private List<String> evidenceList;
}
