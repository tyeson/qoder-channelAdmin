package com.example.project.modules.auth.controller;

import com.example.project.common.result.Result;
import com.example.project.modules.auth.param.LoginParam;
import com.example.project.modules.auth.param.ResetPasswordParam;
import com.example.project.modules.auth.param.SendCodeParam;
import com.example.project.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody LoginParam loginParam) {
        Map<String, String> tokenMap = authService.login(loginParam);
        return Result.success(tokenMap);
    }

    @PostMapping("/send-code")
    public Result<Void> sendCode(@Valid @RequestBody SendCodeParam param) {
        authService.sendCode(param);
        return Result.success();
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordParam param) {
        authService.resetPassword(param);
        return Result.success();
    }
}
