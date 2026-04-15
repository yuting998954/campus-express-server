package com.campus.express.domain.vo.ext;

import lombok.Data;

import java.util.List;

@Data
public class EvalVO {
    private Long id;
    private Long orderId;
    private Long evaluatorId;
    private Long targetUserId;
    private Integer star;
    private String content;
    private List<String> tags;
    private String createTime;
}
