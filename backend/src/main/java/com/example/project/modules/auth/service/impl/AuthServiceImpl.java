package com.example.project.modules.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.project.common.enums.ResultCode;
import com.example.project.common.exception.BusinessException;
import com.example.project.common.utils.JwtUtil;
import com.example.project.modules.auth.param.LoginParam;
import com.example.project.modules.auth.param.ResetPasswordParam;
import com.example.project.modules.auth.param.SendCodeParam;
import com.example.project.modules.auth.service.AuthService;
import com.example.project.modules.system.entity.User;
import com.example.project.modules.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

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

    @Override
    public void sendCode(SendCodeParam param) {
        String contact = param.getContact();
        User user = findUserByContact(contact);
        if (user == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该手机号/邮箱未注册");
        }
        // 验证码固定为 888888，不需要真实发送和存储
    }

    @Override
    public void resetPassword(ResetPasswordParam param) {
        // 验证验证码
        if (!"888888".equals(param.getCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "验证码错误");
        }

        String contact = param.getContact();
        User user = findUserByContact(contact);
        if (user == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该手机号/邮箱未注册");
        }

        // 加密新密码并更新
        String encodedPassword = passwordEncoder.encode(param.getNewPassword());
        user.setPassword(encodedPassword);
        userMapper.updateById(user);
    }

    /**
     * 根据联系方式（手机号或邮箱）查询用户
     *
     * @param contact 联系方式
     * @return 用户信息
     */
    private User findUserByContact(String contact) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 判断是否为纯数字（手机号）
        if (contact.matches("^\\d+$")) {
            wrapper.eq(User::getPhone, contact);
        } else {
            wrapper.eq(User::getEmail, contact);
        }
        wrapper.eq(User::getDeleted, 0);
        return userMapper.selectOne(wrapper);
    }
}
