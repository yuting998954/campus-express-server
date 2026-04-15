package com.campus.express.domain.dto.ext;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class EvalSubmitRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    @NotNull(message = "评价人ID不能为空")
    private Long evaluatorId;
    @NotNull(message = "被评价人ID不能为空")
    private Long targetUserId;
    @NotNull(message = "星级不能为空")
    @Min(value = 1, message = "最小1星")
    @Max(value = 5, message = "最大5星")
    private Integer star;
    private String content;
    private List<String> tags;
}
