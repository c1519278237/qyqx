package com.example.parking.service;

import com.example.parking.pojo.dto.AdminDTO;
import com.example.parking.pojo.dto.AdminRegisterDTO;
import com.example.parking.pojo.dto.UserOrAdminLoginDTO;
import com.example.parking.pojo.entity.Admin;

public interface AdminService {

    Admin login(UserOrAdminLoginDTO userOrAdminLoginDTO);

    void register(AdminRegisterDTO adminRegisterDTO);

    void update(AdminDTO adminDTO);
}
