package com.example.parking.service.Impl;

import com.example.parking.constant.IsDeletedConstant;
import com.example.parking.exception.AccountNotFoundException;
import com.example.parking.exception.PasswordErrorException;
import com.example.parking.mapper.AdminMapper;
import com.example.parking.pojo.dto.AdminDTO;
import com.example.parking.pojo.dto.AdminRegisterDTO;
import com.example.parking.pojo.dto.UserOrAdminLoginDTO;
import com.example.parking.pojo.entity.Admin;
import com.example.parking.pojo.entity.User;
import com.example.parking.service.AdminService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class AdminServiceImpl implements AdminService {
    @Autowired
    private AdminMapper adminMapper;

    @Override
    public Admin login(UserOrAdminLoginDTO userOrAdminLoginDTO) {
        String name = userOrAdminLoginDTO.getName();
        String password = userOrAdminLoginDTO.getPassword();

        if(name == null || "".equals(name)){
            throw new AccountNotFoundException("账号不能为空");
        }

        if(password == null || "".equals(password)){
            throw new PasswordErrorException("密码不能为空");
        }

        Admin admin = adminMapper.getByName(name);

        if(admin == null){
            throw new AccountNotFoundException("账号不存在");
        }

        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if(!password.equals(admin.getPassword())){
            throw new PasswordErrorException("密码错误");
        }

        return admin;
    }

    @Override
    public void register(AdminRegisterDTO adminRegisterDTO) {
        Admin admin = new Admin();

        if(adminRegisterDTO.getName() == null || "".equals(adminRegisterDTO.getName())){
            throw new AccountNotFoundException("账号不能为空");
        }

        if(adminRegisterDTO.getPassword() == null || "".equals(adminRegisterDTO.getPassword())){
            throw new PasswordErrorException("密码不能为空");
        }

        if(adminMapper.getByName(adminRegisterDTO.getName()) != null){
            throw new AccountNotFoundException("账号已存在");
        }

        BeanUtils.copyProperties(adminRegisterDTO,admin);

        admin.setIsDeleted(IsDeletedConstant.NOT_DELETED);
        admin.setPassword(DigestUtils.md5DigestAsHex(admin.getPassword().getBytes()));

        admin.setCreateTime(String.valueOf(LocalDateTime.now()));
        admin.setUpdateTime(String.valueOf(LocalDateTime.now()));

        adminMapper.insert(admin);

    }

    @Override
    public void update(AdminDTO adminDTO) {
        Admin admin = new Admin();
        BeanUtils.copyProperties(adminDTO,admin);

        admin.setUpdateTime(String.valueOf(LocalDateTime.now()));

        adminMapper.update(admin);
    }
}
