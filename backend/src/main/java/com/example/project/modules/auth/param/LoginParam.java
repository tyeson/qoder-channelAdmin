package com.example.project.modules.auth.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginParam {

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "账号只能包含数字和英文字母")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 7, max = 15, message = "密码长度必须大于6位小于16位")
    private String password;
}
