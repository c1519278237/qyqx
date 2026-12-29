package com.example.parking.controller.user;

import com.example.parking.constant.JwtClaimsConstant;
import com.example.parking.pojo.dto.UserOrAdminLoginDTO;
import com.example.parking.pojo.dto.UserRegisterDTO;
import com.example.parking.pojo.entity.User;
import com.example.parking.pojo.vo.UserOrAdminLoginVO;
import com.example.parking.properties.JwtProperties;
import com.example.parking.service.UserService;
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
@Api(tags = "用户方面")
@RequestMapping("/user")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtProperties jwtProperties;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<UserOrAdminLoginVO> login(@RequestBody UserOrAdminLoginDTO userOrAdminLoginDTO){

        User user = userService.login(userOrAdminLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID,user.getId());
        claims.put(JwtClaimsConstant.USERNAME,user.getName());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        UserOrAdminLoginVO userOrAdminLoginVO = UserOrAdminLoginVO.builder()
                .id(user.getId())
                .name(user.getName())
                .token(token)
                .sex(user.getSex())
                .phone(user.getPhone())
                .build();

        return Result.success(userOrAdminLoginVO);
    }

    @PostMapping("/register")
    @ApiOperation(value = "注册")
    public Result register(@RequestBody UserRegisterDTO userRegisterDTO){
        userService.register(userRegisterDTO);
        return Result.success();
    }

}
