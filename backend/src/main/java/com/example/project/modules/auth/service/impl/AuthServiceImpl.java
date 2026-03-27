package com.example.project.modules.auth.service.impl;

import com.example.project.common.enums.ResultCode;
import com.example.project.common.exception.BusinessException;
import com.example.project.common.utils.JwtUtil;
import com.example.project.modules.auth.param.LoginParam;
import com.example.project.modules.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public Map<String, String> login(LoginParam loginParam) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(loginParam.getUsername(), loginParam.getPassword());
            
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            
            String token = jwtUtil.generateToken(authentication.getName());
            
            Map<String, String> result = new HashMap<>();
            result.put("token", token);
            return result;
        } catch (BadCredentialsException e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
    }
}
