package com.example.parking.service;

import com.example.parking.pojo.dto.UserOrAdminLoginDTO;
import com.example.parking.pojo.dto.UserRegisterDTO;
import com.example.parking.pojo.entity.User;

public interface UserService {

    User login(UserOrAdminLoginDTO userOrAdminLoginDTO);

    void register(UserRegisterDTO userRegisterDTO);
}
