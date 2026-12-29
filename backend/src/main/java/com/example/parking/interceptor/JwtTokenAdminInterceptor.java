package com.example.parking.interceptor;

import com.example.parking.constant.JwtClaimsConstant;
import com.example.parking.context.BaseContext;
import com.example.parking.exception.UnAuthorizedException;
import com.example.parking.properties.JwtProperties;
import com.example.parking.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        if (!(handler instanceof HandlerMethod)) {

            return true;
        }

        String token = request.getHeader(jwtProperties.getAdminTokenName());

        try {

            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long adminId = Long.valueOf(claims.get(JwtClaimsConstant.ADMIN_ID).toString());

            BaseContext.setCurrentId(adminId);

            return true;
        } catch (Exception ex) {

            response.setStatus(401);
            throw new UnAuthorizedException("请先登录");
        }
    }
}
