package com.example.parking.controller.admin;

import com.example.parking.constant.JwtClaimsConstant;
import com.example.parking.pojo.dto.AdminDTO;
import com.example.parking.pojo.dto.AdminRegisterDTO;
import com.example.parking.pojo.dto.UserOrAdminLoginDTO;
import com.example.parking.pojo.entity.Admin;
import com.example.parking.pojo.entity.User;
import com.example.parking.pojo.vo.UserOrAdminLoginVO;
import com.example.parking.properties.JwtProperties;
import com.example.parking.service.AdminService;
import com.example.parking.utils.JwtUtil;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@Api(tags = "管理员登录注册")
@Slf4j
public class AdminController {
    @Autowired
    private AdminService adminService;
    @Autowired
    private JwtProperties jwtProperties;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<UserOrAdminLoginVO> login(@RequestBody UserOrAdminLoginDTO userOrAdminLoginDTO) {

        Admin admin = adminService.login(userOrAdminLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.ADMIN_ID,admin.getId());
        claims.put(JwtClaimsConstant.USERNAME,admin.getName());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        UserOrAdminLoginVO userOrAdminLoginVO = UserOrAdminLoginVO.builder()
                .id(admin.getId())
                .name(admin.getName())
                .token(token)
                .build();

        return Result.success(userOrAdminLoginVO);
    }

    @PostMapping("/logout")
    @ApiOperation("登出")
    public Result logout(){
        return Result.success();
    }

    @PostMapping("/register")
    @ApiOperation("注册")
    public Result register(@RequestBody AdminRegisterDTO adminRegisterDTO){
        adminService.register(adminRegisterDTO);
        return Result.success();
    }

    @PostMapping("/update")
    @ApiOperation("修改信息")
    public Result update(@RequestBody AdminDTO adminDTO){
        adminService.update(adminDTO);
        return Result.success();
    }

}
