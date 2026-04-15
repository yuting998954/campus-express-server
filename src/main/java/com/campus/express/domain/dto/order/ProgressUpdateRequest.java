package com.campus.express.domain.dto.order;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ProgressUpdateRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    @NotBlank(message = "进度状态不能为空")
    private String progressStatus; // picked:取件完成, shipping:配送中, delivered:送达完成
    
    private String proofImagePath; // 凭证图片路径（可选）
}
