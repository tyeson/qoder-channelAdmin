package com.example.project.modules.auth.service;

import com.example.project.modules.auth.param.LoginParam;
import com.example.project.modules.auth.param.ResetPasswordParam;
import com.example.project.modules.auth.param.SendCodeParam;

import java.util.Map;

public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginParam 登录参数
     * @return 包含 token 的 Map
     */
    Map<String, String> login(LoginParam loginParam);

    /**
     * 发送验证码
     *
     * @param param 发送验证码参数
     */
    void sendCode(SendCodeParam param);

    /**
     * 重置密码
     *
     * @param param 重置密码参数
     */
    void resetPassword(ResetPasswordParam param);
}
