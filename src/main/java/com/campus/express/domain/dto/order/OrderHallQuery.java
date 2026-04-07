package com.campus.express.domain.dto.order;

import lombok.Data;

@Data
public class OrderHallQuery {
    private String keyword;
    private Boolean urgent;
    private String weightType;
}
