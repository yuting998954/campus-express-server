package com.campus.express.domain.vo.ext;

import lombok.Data;

@Data
public class AdminInfoVO {
    private Long id;
    private String phone;
    private String nickname;
    private Integer role;
}
