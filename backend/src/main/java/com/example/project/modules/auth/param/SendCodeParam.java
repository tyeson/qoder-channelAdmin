package com.example.project.modules.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendCodeParam {
    @NotBlank(message = "联系方式不能为空")
    private String contact;  // 手机号或邮箱
}
