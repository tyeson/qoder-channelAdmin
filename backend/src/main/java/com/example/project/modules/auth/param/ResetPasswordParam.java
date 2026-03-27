package com.example.project.modules.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordParam {
    @NotBlank(message = "联系方式不能为空")
    private String contact;
    @NotBlank(message = "验证码不能为空")
    private String code;
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
