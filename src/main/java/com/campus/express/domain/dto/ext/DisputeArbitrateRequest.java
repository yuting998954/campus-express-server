package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class DisputeArbitrateRequest {
    @NotNull(message = "纠纷ID不能为空")
    private Long disputeId;
    @NotNull(message = "责任判定不能为空")
    private Integer liability; // 0申请人责任 1被申请人责任 2双方责任
    @NotBlank(message = "处理结果不能为空")
    private String result;
    private String comment;
}
