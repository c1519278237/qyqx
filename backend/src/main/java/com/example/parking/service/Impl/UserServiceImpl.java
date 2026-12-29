package com.example.parking.service.Impl;

import com.example.parking.constant.RoleTypeConstant;
import com.example.parking.exception.AccountAlreadyExistException;
import com.example.parking.exception.AccountNotFoundException;
import com.example.parking.exception.PasswordErrorException;
import com.example.parking.mapper.UserMapper;
import com.example.parking.pojo.dto.UserOrAdminLoginDTO;
import com.example.parking.pojo.dto.UserRegisterDTO;
import com.example.parking.pojo.entity.User;
import com.example.parking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(UserOrAdminLoginDTO userOrAdminLoginDTO) {
        String name = userOrAdminLoginDTO.getName();
        String password = userOrAdminLoginDTO.getPassword();

        if(name == null || "".equals(name)){
            throw new AccountNotFoundException("账号不能为空");
        }

        if(password == null || "".equals(password)){
            throw new PasswordErrorException("密码不能为空");
        }

        User user = userMapper.getByName(name);

        if(user == null){
            throw new AccountNotFoundException("账号不存在");
        }

        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if(!password.equals(user.getPassword())){
            throw new PasswordErrorException("密码错误");
        }

        return user;
    }

    @Override
    public void register(UserRegisterDTO userRegisterDTO) {
        User user = new User();

        if(userRegisterDTO.getName() == null || "".equals(userRegisterDTO.getName())){
            throw new AccountNotFoundException("账号不能为空");
        }

        if(userRegisterDTO.getPassword() == null || "".equals(userRegisterDTO.getPassword())){
            throw new PasswordErrorException("密码不能为空");
        }

        user.setName(userRegisterDTO.getName());
        user.setPassword(DigestUtils.md5DigestAsHex(userRegisterDTO.getPassword().getBytes()));
        user.setSex(userRegisterDTO.getSex());
        user.setType(RoleTypeConstant.USER_TYPE);

        if(!(userMapper.getByName(user.getName())==null)){
            throw new AccountAlreadyExistException("账号已存在");
        }

        userMapper.register(user);

    }
}
