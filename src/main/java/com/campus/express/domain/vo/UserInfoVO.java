package com.campus.express.domain.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long id;
    private String phone;
    private Integer role;
    private String nickname;
    private Integer verifyStatus;
    private Integer creditScore;
    private Integer status;


}
