package com.user_service.mapper;

import com.user_service.controller.repquest.UserSingUpReq;
import com.user_service.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "mobile", source = "mobileNo")
    User mapUser(UserSingUpReq userSignUpReq);
}
