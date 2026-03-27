# 后端参考文档 (Spring Boot)

## 完整目录结构

```
backend/
├── pom.xml                                  # Maven 配置
├── mvnw / mvnw.cmd                          # Maven Wrapper
│
├── src/
│   ├── main/
│   │   ├── java/com/example/project/
│   │   │   ├── ProjectApplication.java
│   │   │   │
│   │   │   ├── config/                      # 配置类
│   │   │   │   ├── WebConfig.java           # 跨域、拦截器
│   │   │   │   ├── SecurityConfig.java      # Spring Security 配置
│   │   │   │   ├── RedisConfig.java         # Redis 序列化配置
│   │   │   │   ├── MybatisConfig.java       # MyBatis Plus 配置
│   │   │   │   ├── SwaggerConfig.java       # OpenAPI 文档配置
│   │   │   │   └── properties/              # 自定义配置属性
│   │   │   │       ├── AppProperties.java
│   │   │   │       └── JwtProperties.java
│   │   │   │
│   │   │   ├── common/                      # 公共模块
│   │   │   │   ├── constant/
│   │   │   │   │   ├── CommonConstant.java
│   │   │   │   │   ├── CacheConstant.java
│   │   │   │   │   └── SecurityConstant.java
│   │   │   │   ├── enums/
│   │   │   │   │   ├── ResultCode.java
│   │   │   │   │   ├── UserStatus.java
│   │   │   │   │   └── Gender.java
│   │   │   │   ├── exception/
│   │   │   │   │   ├── BusinessException.java
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   └── ErrorCode.java
│   │   │   │   ├── result/
│   │   │   │   │   ├── Result.java
│   │   │   │   │   └── PageResult.java
│   │   │   │   └── utils/
│   │   │   │       ├── JwtUtil.java
│   │   │   │       ├── SecurityUtil.java
│   │   │   │       ├── RedisUtil.java
│   │   │   │       └── DateUtil.java
│   │   │   │
│   │   │   ├── security/                    # 安全认证模块
│   │   │   │   ├── filter/
│   │   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   │   └── RateLimitFilter.java
│   │   │   │   ├── handler/
│   │   │   │   │   ├── AuthenticationEntryPoint.java
│   │   │   │   │   └── AccessDeniedHandler.java
│   │   │   │   ├── service/
│   │   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   │   └── model/
│   │   │   │       └── LoginUser.java
│   │   │   │
│   │   │   ├── modules/                     # 业务模块
│   │   │   │   ├── system/
│   │   │   │   │   ├── controller/
│   │   │   │   │   │   ├── UserController.java
│   │   │   │   │   │   ├── RoleController.java
│   │   │   │   │   │   ├── MenuController.java
│   │   │   │   │   │   └── DeptController.java
│   │   │   │   │   ├── service/
│   │   │   │   │   │   ├── UserService.java
│   │   │   │   │   │   ├── impl/
│   │   │   │   │   │   │   ├── UserServiceImpl.java
│   │   │   │   │   │   │   └── RoleServiceImpl.java
│   │   │   │   │   │   └── dto/
│   │   │   │   │   │       ├── UserDTO.java
│   │   │   │   │   │       ├── UserQuery.java
│   │   │   │   │   │       └── UserVO.java
│   │   │   │   │   ├── mapper/
│   │   │   │   │   │   ├── UserMapper.java
│   │   │   │   │   │   └── xml/
│   │   │   │   │   │       └── UserMapper.xml
│   │   │   │   │   ├── entity/
│   │   │   │   │   │   ├── User.java
│   │   │   │   │   │   ├── Role.java
│   │   │   │   │   │   └── Menu.java
│   │   │   │   │   └── param/
│   │   │   │   │       ├── UserCreateParam.java
│   │   │   │   │       ├── UserUpdateParam.java
│   │   │   │   │       └── UserQueryParam.java
│   │   │   │   │
│   │   │   │   └── generator/               # 代码生成器（可选）
│   │   │   │       ├── CodeGenerator.java
│   │   │   │       └── template/
│   │   │   │
│   │   │   └── aspect/                      # AOP 切面
│   │   │       ├── LogAspect.java
│   │   │       └── RateLimitAspect.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── application-test.yml
│   │       ├── mapper/system/               # MyBatis XML 映射
│   │       │   └── UserMapper.xml
│   │       ├── db/                          # 数据库脚本
│   │       │   ├── schema.sql
│   │       │   └── data.sql
│   │       └── i18n/
│   │           ├── messages.properties
│   │           └── messages_zh_CN.properties
│   │
│   └── test/java/com/example/project/
│       ├── ProjectApplicationTests.java
│       └── modules/system/
│           └── UserServiceTest.java
│
├── dockerfile
└── docker-entrypoint.sh
```

---

## 应用配置

```yaml
# application.yml
server:
  port: 8080

spring:
  application:
    name: fullstack-project
  profiles:
    active: dev

  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/project_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:password}

  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD:}
    database: 0
    timeout: 5000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.example.project.modules.**.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

# JWT 配置
jwt:
  secret: ${JWT_SECRET:your-secret-key}
  expiration: 86400000 # 24小时
  header: Authorization
  token-prefix: Bearer

# 日志配置
logging:
  level:
    com.example.project: DEBUG
```

---

## 统一响应封装

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public static <T> Result<T> error(ResultCode code) {
        Result<T> result = new Result<>();
        result.setCode(code.getCode());
        result.setMessage(code.getMessage());
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
```

## Controller 示例

```java
@RestController
@RequestMapping("/system/user")
@Tag(name = "用户管理")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/page")
    @Operation(summary = "分页查询用户")
    public Result<PageResult<UserVO>> page(UserQueryParam param) {
        return Result.success(userService.page(param));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @PostMapping
    @Operation(summary = "创建用户")
    @PreAuthorize("@ss.hasPermi('system:user:create')")
    public Result<Long> create(@Valid @RequestBody UserCreateParam param) {
        return Result.success(userService.create(param));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户")
    @PreAuthorize("@ss.hasPermi('system:user:update')")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody UserUpdateParam param) {
        userService.update(id, param);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    @PreAuthorize("@ss.hasPermi('system:user:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }
}
```

## 全局异常处理器

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return Result.error(message);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e) {
        return Result.error(ResultCode.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("未知错误", e);
        return Result.error(ResultCode.INTERNAL_ERROR);
    }
}
```

## 实体类示例

```java
@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```
