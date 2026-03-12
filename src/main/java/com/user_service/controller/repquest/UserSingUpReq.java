package com.user_service.controller.repquest;

import lombok.Data;

@Data
public class UserSingUpReq {

    private String username;
    private String password;
    private String email;
    private String mobileNo;

}
