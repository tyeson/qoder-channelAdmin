package com.example.project.modules.auth.service;

import com.example.project.modules.auth.param.LoginParam;

import java.util.Map;

public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginParam 登录参数
     * @return 包含 token 的 Map
     */
    Map<String, String> login(LoginParam loginParam);
}
