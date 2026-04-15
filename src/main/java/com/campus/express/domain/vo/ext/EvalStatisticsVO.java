package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class EvalStatisticsVO {
    private Integer totalCount;
    private Double avgScore;
    private Double positiveRate;
    private Integer star5Count;
    private Integer star4Count;
    private Integer star3Count;
    private Integer star2Count;
    private Integer star1Count;
}
