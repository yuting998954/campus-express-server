package com.campus.express.domain.vo.ext;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class DisputeDetailVO {
    private DisputeVO dispute;
    private OrderDetailVO orderDetail;
    private List<String> evidenceList;
}
