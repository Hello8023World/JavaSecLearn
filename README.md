# Java 鉴权方式大全（20 个独立可启动项目）

本目录包含 **20 个 Java 鉴权演示项目**，覆盖 JDK 原生、自定义实现、主流框架、策略引擎/标准等全部常见鉴权方式。每个项目**独立启动、独立端口（8081~8100）**，共用同一个 MySQL 数据库 `auth_demo`。

---

## 一、环境准备（已在本机配置完成）

| 组件 | 版本 | 路径 |
|------|------|------|
| JDK | 17 | `D:\java`（JAVA_HOME） |
| Maven | 3.8.1 | `D:\apache-maven-3.8.1`（已配置阿里云镜像） |
| MySQL | 5.7.26 | root / 123456 |
| Tomcat | 9.0.104 | `D:\apache-tomcat-9.0.104`（备用；各项目用内嵌 Tomcat，无需手动部署） |

数据库脚本：`sql/init.sql`（首次运行已初始化，可重复执行）。

## 二、四类用户角色（所有项目通用，页面均展示）

| 账号 | 密码 | 角色 | 角色编码 |
|------|------|------|----------|
| admin | 123456 | 系统管理员 | SYS_ADMIN |
| auditor | 123456 | 审计管理员 | AUDIT_ADMIN |
| security | 123456 | 安全管理员 | SECURITY_ADMIN |
| user | 123456 | 普通用户 | NORMAL_USER |

数据库表：`sys_user`、`sys_role`、`sys_permission`、`sys_role_permission`。

## 三、20 个项目总览

| # | 目录 | 鉴权方式 | 端口 | 访问路径 | 分类 |
|---|------|----------|------|----------|------|
| 1 | `01-native-servlet` | 原生 Servlet + Filter + Session | 8081 | `/native` | 自定义 |
| 2 | `02-annotation-aop` | 自定义注解 + AOP | 8082 | `/aop` | 自定义 |
| 3 | `03-interceptor` | MVC 拦截器 | 8083 | `/interceptor` | 自定义 |
| 4 | `04-spring-security` | Spring Security formLogin | 8084 | `/security` | 框架 |
| 5 | `05-spring-security-jwt` | Security + JWT | 8085 | `/jwt` | 无状态 |
| 6 | `06-shiro` | Shiro Realm + 过滤链 | 8086 | `/shiro` | 框架 |
| 7 | `07-sa-token` | Sa-Token | 8087 | `/satoken` | 框架 |
| 8 | `08-jaas` | JAAS | 8088 | `/jaas` | JDK 原生 |
| 9 | `09-securitymanager` | SecurityManager（废弃） | 8089 | `/secmgr` | JDK 原生 |
| 10 | `10-jsr250` | JSR-250 注解 | 8090 | `/jsr250` | JDK 原生 |
| 11 | `11-security-method` | 方法注解 + SpEL | 8091 | `/method` | Security 高级 |
| 12 | `12-security-acl` | ACL 域对象 | 8092 | `/acl` | Security 高级 |
| 13 | `13-shiro-annotation` | Shiro 注解式 | 8093 | `/shiroanno` | 框架 |
| 14 | `14-shiro-programmatic` | Shiro 编程式 | 8094 | `/shiroprog` | 框架 |
| 15 | `15-policy-pattern` | 策略模式 + 表达式 | 8095 | `/policy` | 策略引擎 |
| 16 | `16-casbin` | Casbin（RBAC/ABAC） | 8096 | `/casbin` | 策略引擎 |
| 17 | `17-oauth2-scope` | OAuth2 / JWT Scope | 8097 | `/oauth2` | 标准 |
| 18 | `18-jacc` | JACC 容器鉴权 | 8098 | `/jacc` | 标准 |
| 19 | `19-keycloak` | Keycloak 外部 IdP | 8099 | `/keycloak` | 标准 |
| 20 | `20-native-servlet-config` | 原生 Servlet + 配置文件规则（无 @Bean） | 8100 | `/nativeconfig` | 自定义 / 配置驱动 |

---

## 四、编译与启动方式

### 4.1 IntelliJ IDEA 编译/运行（推荐）

1. **打开项目**：IDEA → `File` → `Open` → 选择根目录 `E:\AIwork\JavaAuthentication`。IDEA 会识别为 Maven 多模块工程（根 `pom.xml` 含 20 个 `<module>`）。
2. **配置 JDK 17**：`File` → `Project Structure` → `Project` → SDK 选 `D:\java`（JDK 17）；`Project language level` 选 17。
3. **配置 Maven**：`Settings` → `Build, Execution, Deployment` → `Maven` → `Maven home` 设为 `D:\apache-maven-3.8.1`，`User settings file` 勾选 `~/.m2/settings.xml`（已配阿里云镜像）。
4. **编译全部**：右侧 Maven 面板 → 根项目 `java-auth-parent` → `Lifecycle` → 双击 `package`（或 `clean` → `package`）。跳过测试可点工具栏闪电图标（Toggle Skip Tests Mode）。
5. **编译单个项目**：Maven 面板展开对应子模块 → `Lifecycle` → `package`。
6. **运行单个项目**（两种方式）：
   - 方式一：Maven 面板 → 子模块 → `Plugins` → `spring-boot` → `spring-boot:run`。
   - 方式二：展开子模块 `src/main/java` → 右键主类（如 `NativeAuthApplication`）→ `Run '...main()'`。IDEA 会启动内嵌 Tomcat。
7. **首次导入**：等待 IDEA 下载 Maven 依赖完成（右下角进度条结束）；若依赖解析失败，检查第 3 步的镜像配置并 `Reimport All Maven Projects`（Maven 面板左上角刷新图标）。

> 提示：每个项目都是独立的 Spring Boot 应用，主类上都有 `@SpringBootApplication`，直接用 IDEA 的 Run 即可，无需部署到外部 Tomcat。

### 4.2 命令行单个启动

```bash
cd E:\AIwork\JavaAuthentication
set JAVA_HOME=D:\java
java -jar 01-native-servlet\target\01-native-servlet-1.0.0.jar
```

把 `01-native-servlet` 换成其它目录即可分别启动。

### 4.3 一键启动全部

双击根目录 `start-all.bat`：自动初始化数据库 → 编译全部 → 打开 20 个窗口分别启动。

### 4.4 命令行编译全部

```bash
set JAVA_HOME=D:\java
D:\apache-maven-3.8.1\bin\mvn clean package -DskipTests
```

### 4.5 停止全部服务

双击根目录 `stop-all.bat`：按端口 8081~8100 精确查找 LISTENING 的 Java 进程并结束（会校验进程名是 `java.exe`，避免误杀其它程序），不影响手动启动的其它 Java 程序。

---

## 五、通用演示步骤

1. 打开对应端口首页，如 <http://localhost:8081/native/index.html>。
2. 页面展示「系统管理员 / 审计管理员 / 安全管理员 / 普通用户」四类角色。
3. 登录（默认 admin / 123456），点击「访问受保护资源」验证鉴权。
4. 框架/注解类项目提供 `/api/system`、`/api/audit` 分级接口，可验证越权拦截（403）。
5. 特殊入参接口：
   - 项目 8/15/16/18：认证/决策通过查询参数传入（如 `/api/check?username=admin&password=123456&resource=system&action=write`）。
   - 项目 17/19（Token 类）：先 `POST /api/token` 拿 `access_token`，再带 `Authorization: Bearer <token>` 访问受保护接口。
   - 项目 20：访问 `/api/config` 查看当前生效规则；可用 `-Dauth.config.file=...` 指定外部规则文件，验证改配置不改代码。

---

## 六、各项目详解（介绍 / 原理 / 流程图 / 关键点）

全部 20 个项目的分类总览（项目 20 在“自定义 / 配置驱动”分组中）：

```mermaid
flowchart LR
    subgraph CUSTOM["自定义 / 配置驱动"]
        P1["01 原生 Servlet+Filter :8081"]
        P2["02 注解+AOP :8082"]
        P3["03 Interceptor :8083"]
        P20["20 配置文件驱动 Servlet :8100"]
    end
    subgraph JDK["JDK 原生"]
        P8["08 JAAS :8088"]
        P9["09 SecurityManager :8089"]
        P10["10 JSR-250 :8090"]
    end
    subgraph FRAME["主流框架"]
        P4["04 Spring Security :8084"]
        P5["05 Security+JWT :8085"]
        P6["06 Shiro Realm :8086"]
        P7["07 Sa-Token :8087"]
        P13["13 Shiro 注解式 :8093"]
        P14["14 Shiro 编程式 :8094"]
    end
    subgraph ADV["高级 / 策略引擎 / 标准"]
        P11["11 方法注解+SpEL :8091"]
        P12["12 ACL 域对象 :8092"]
        P15["15 策略模式 :8095"]
        P16["16 Casbin :8096"]
        P17["17 OAuth2 Scope :8097"]
        P18["18 JACC :8098"]
        P19["19 Keycloak IdP :8099"]
    end
```

### 项目 1：原生 Servlet + Filter + Session（8081 `/native`）

**介绍**：完全不使用任何框架，仅用 Java Servlet 规范原生 API 实现鉴权，是理解鉴权底层原理的最佳起点。

**鉴权原理**：登录 Servlet 接收账号密码，直接 JDBC 查询 MySQL；校验通过后把用户信息写入 `HttpSession`。受保护资源前注册一个原生 `Filter`，每次请求检查 Session 中是否有登录标记，没有就返回 401，有则放行到目标 Servlet。状态保存在服务端 Session（依赖 JSESSIONID Cookie）。

```mermaid
flowchart TD
    A["浏览器 POST /api/login"] --> B["LoginServlet<br/>读取账号密码"]
    B --> C["DbUtil JDBC 查 MySQL"]
    C -->|校验通过| D["写入 HttpSession<br/>LOGIN_USER / ROLE_CODE"]
    D --> E["返回登录成功 JSON + Cookie"]
    E --> F["浏览器 GET /api/profile<br/>携带 JSESSIONID"]
    F --> G{"AuthFilter 检查<br/>Session 是否有 LOGIN_USER"}
    G -->|无| H["返回 401 未登录"]
    G -->|有| I["ProfileServlet<br/>从 Session 读取用户/角色"]
    I --> J["返回用户信息 JSON"]
```

**关键点**：
- 认证：JDBC 查库比对明文密码（演示）。
- 会话：`HttpSession` 存登录态，客户端靠 JSESSIONID Cookie。
- 拦截：`FilterRegistrationBean` 注册原生 Filter，拦截 `/api/profile`。
- 无框架、无注解，最能体现"认证→会话→拦截"本质。

---

### 项目 2：自定义注解 + Spring AOP（8082 `/aop`）

**介绍**：自己定义 `@RequireRole` 注解，用 Spring AOP 切面在方法执行前统一鉴权，是"方法级权限"的典型自定义实现。

**鉴权原理**：登录成功后角色写入 Session。Controller 方法上标注 `@RequireRole("SYS_ADMIN")`。AOP 切面拦截所有带该注解的方法，通过反射取出注解声明的允许角色，从 `RequestContextHolder` 拿到当前请求的 Session，比对角色：未登录 401、角色不匹配 403、匹配则用 `pjp.proceed()` 放行执行方法。

```mermaid
flowchart TD
    A["浏览器登录"] --> B["Session 写入 ROLE_CODE"]
    B --> C["调用 @RequireRole 标注的方法"]
    C --> D["AOP 切面 Around 拦截"]
    D --> E["反射取注解 value 允许角色"]
    D --> F["RequestContextHolder 取 Session 当前角色"]
    E --> G{"角色校验"}
    F --> G
    G -->|未登录| H["401"]
    G -->|不匹配| I["403"]
    G -->|匹配| J["pjp.proceed 执行目标方法"]
```

**关键点**：
- 注解：`@Target(METHOD/TYPE)` + `@Retention(RUNTIME)`，运行时反射可读。
- 切面：`@Around("@annotation(...) || @within(...)")`，同时支持方法级和类级。
- 修复记录：切点参数绑定曾导致 null → 500，改为反射取注解解决。
- 优点：业务方法与鉴权逻辑解耦，细粒度到方法。

---

### 项目 3：Spring MVC HandlerInterceptor（8083 `/interceptor`）

**介绍**：使用 Spring MVC 的拦截器在 Controller 之前做 URL 级别鉴权，是 Spring Web 项目最常用的自定义拦截方式。

**鉴权原理**：实现 `HandlerInterceptor` 的 `preHandle`，通过 `WebMvcConfigurer.addInterceptors` 注册并指定拦截路径 `/api/**`、排除 `/api/login`。请求进入 Controller 前先执行拦截器，检查 Session：未登录直接写回 401 并 `return false` 阻断；已登录放行。Controller 内部再做更细的角色判断。

```mermaid
flowchart TD
    A["请求 /api/profile"] --> B["DispatcherServlet"]
    B --> C["AuthInterceptor.preHandle"]
    C --> D{"Session 有 LOGIN_USER?"}
    D -->|无| E["写 401 JSON<br/>return false 阻断"]
    D -->|有| F["放行到 Controller"]
    F --> G["Controller 内按角色判断<br/>系统/审计接口"]
    G --> H["返回业务数据"]
```

**关键点**：
- 拦截器只作用于 spring-mvc 请求，比 Filter 更贴近 Controller，能拿到 Handler 信息。
- `addPathPatterns` / `excludePathPatterns` 控制拦截范围。
- `preHandle` 返回 false 即中断请求链。
- URL 级拦截 + Controller 内角色判断，两层配合。

---

### 项目 4：Spring Security 框架（8084 `/security`）

**介绍**：使用企业级标准安全框架 Spring Security，演示表单登录（`formLogin`）与基于角色的 URL 授权。

**鉴权原理**：Spring Security 通过一条 FilterChain 介入所有请求。`formLogin().loginProcessingUrl("/api/login")` 接管登录请求，交给 `AuthenticationManager` 比对 `UserDetailsService` 提供的用户；成功回调写回 JSON 并把安全上下文存入 Session。授权规则用 `antMatchers(...).hasRole("ADMIN")` 声明，框架自动在访问前校验，不满足走 `accessDeniedHandler` 返回 403。

```mermaid
flowchart TD
    A["请求"] --> B["SecurityFilterChain<br/>一系列安全过滤器"]
    B --> C{"是否登录请求 /api/login?"}
    C -->|是| D["AuthenticationManager<br/>UserDetailsService 查用户"]
    D -->|成功| E["SecurityContext 存 Session<br/>successHandler 返回 JSON"]
    C -->|否| F{"antMatchers 授权校验<br/>hasRole / authenticated"}
    F -->|未登录| G["authenticationEntryPoint → 401"]
    F -->|角色不足| H["accessDeniedHandler → 403"]
    F -->|通过| I["Controller 业务接口"]
```

**关键点**：
- `hasRole("ADMIN")` 对应权限 `ROLE_ADMIN`（框架自动加 `ROLE_` 前缀）。
- 演示用 `NoOpPasswordEncoder` 明文比对；生产必须换 BCrypt。
- CSRF 已关闭（前后端分离/演示需要）。
- 登录成功/失败、未登录、越权均自定义 Handler 返回 JSON，便于前端统一处理。

---

### 项目 5：Spring Security + JWT 无状态鉴权（8085 `/jwt`）

**介绍**：前后端分离场景主流方案。登录签发 JWT，服务端不保存会话，靠 Token 自包含信息完成鉴权。

**鉴权原理**：登录时用 `JwtUtil` 签发 JWT（Header.Payload.Signature，Payload 含 `sub` 用户名和 `role` 角色，HMAC-SHA256 签名）。客户端后续请求在 `Authorization: Bearer <token>` 携带。自定义 `JwtFilter`（OncePerRequestFilter）在每个请求前解析并验签 Token，把用户名和角色构造成 `Authentication` 注入 `SecurityContext`。Session 策略设为 `STATELESS`，授权规则用 `hasRole` 校验 Token 中的角色。

```mermaid
flowchart TD
    A["POST /api/auth/login"] --> B["DbUtil 查库校验"]
    B -->|成功| C["JwtUtil 签发 JWT<br/>含 role claim"]
    C --> D["返回 token 给客户端"]
    D --> E["客户端带 Bearer Token 请求"]
    E --> F["JwtFilter 拦截"]
    F --> G{"验签 + 解析 claims"}
    G -->|无效/过期| H["401"]
    G -->|有效| I["构造 Authentication<br/>注入 SecurityContext"]
    I --> J{"hasRole 授权"}
    J -->|不足| K["403"]
    J -->|通过| L["Controller 返回数据"]
```

**关键点**：
- 无状态：`SessionCreationPolicy.STATELESS`，服务端无 Session，天然支持分布式。
- JWT 三段式，角色写在 claim 里；签名防篡改。
- 关键修复：`Authorization` 请求头 + `Bearer ` 前缀解析；伪造/过期 Token 返回 401。
- 缺点：Token 无法主动失效（无黑名单），需配合短过期时间 + Refresh Token。

### 项目 6：Apache Shiro Realm + 过滤链（8086 `/shiro`）

**介绍**：Apache Shiro 经典用法，通过自定义 Realm 连接数据库，用 URL 过滤链规则做认证授权。

**鉴权原理**：登录时 `Subject.login(UsernamePasswordToken)` → Shiro 调用自定义 `AuthRealm.doGetAuthenticationInfo` 查库认证；授权时 `doGetAuthorizationInfo` 按用户名查角色并加入 `AuthorizationInfo`。URL 过滤链定义规则：`/api/system = authc, roles[SYS_ADMIN]`、`/api/audit = authc, roles[SYS_ADMIN,AUDIT_ADMIN]`、`/api/** = authc`。请求时 Shiro 按规则依次执行认证/角色过滤器。

```mermaid
flowchart TD
    A["请求 /api/system"] --> B["Shiro 过滤链匹配规则"]
    B --> C["authc 过滤器: 是否认证?"]
    C -->|否| D["RestAuthFilter → 401"]
    C -->|是| E["roles[SYS_ADMIN] 过滤器"]
    E --> F{"AuthRealm 加载的角色"}
    F -->|不匹配| G["RestRolesFilter → 403"]
    F -->|匹配| H["Controller 业务接口"]
```

**关键点**：
- Realm 是 Shiro 的数据源桥梁，认证（`doGetAuthenticationInfo`）与授权（`doGetAuthorizationInfo`）分离。
- 自定义 `RestAuthFilter`/`RestRolesFilter` 把默认 302 重定向改为 JSON 401/403。
- `shiroFilterFactoryBean` 这个 bean 名必须与 starter 查找名一致（踩坑点）。
- 支持 RememberMe、Session 管理等企业特性。

---

### 项目 7：Sa-Token 国产框架（8087 `/satoken`）

**介绍**：国产轻量鉴权框架，API 简洁，`StpUtil` 一行登录，注解式鉴权，非常适合国内项目。

**鉴权原理**：登录调 `StpUtil.login(username)` 生成 Token 并写入会话；实现 `StpInterface` 从数据库按账号加载角色/权限列表（框架回调）。全局 `SaInterceptor` 拦截 `/api/**` 执行 `StpUtil.checkLogin()`。方法上用 `@SaCheckRole("SYS_ADMIN")` 注解，框架校验当前 Token 对应账号的角色。`GlobalExceptionHandler` 捕获 `NotLoginException`→401、`NotRoleException`→403。

```mermaid
flowchart TD
    A["POST /api/login"] --> B["DbUtil 查库"]
    B --> C["StpUtil.login 生成 Token"]
    D["请求 /api/system"] --> E["SaInterceptor checkLogin"]
    E -->|未登录| F["NotLoginException → 全局处理 401"]
    E -->|已登录| G["@SaCheckRole 注解校验"]
    G --> H["StpInterface 从 DB 加载角色"]
    H -->|角色不足| I["NotRoleException → 403"]
    H -->|通过| J["Controller 返回数据"]
```

**关键点**：
- `StpInterface` 必须由 Spring 托管，把角色/权限从 DB 提供给框架（踩坑点：手动 add 角色无效）。
- 注解 `@SaCheckRole(mode=OR)` 支持多角色任一匹配。
- 全局异常处理器规范化 401/403，避免默认 500。
- Token 默认存 Cookie，也支持 Header 传递，可踢人下线、同端互斥等。

---

### 项目 8：JDK 原生 JAAS（8088 `/jaas`）

**介绍**：Java Authentication and Authorization Service，JDK 自带的可插拔认证授权框架，常用于 JAAS 登录模块与容器安全。

**鉴权原理**：通过编程式 `Configuration` 注册自定义 `DbLoginModule`（等价于 jaas.config 文件）。`LoginContext.login()` 触发 LoginModule：`CallbackHandler` 提供账号密码 → `login()` 查库认证 → `commit()` 向 `Subject` 添加 `UserPrincipal`（用户）与 `RolePrincipal`（角色）。授权时遍历 `Subject` 的 Principal 集合，检查是否包含指定角色 Principal。

```mermaid
flowchart TD
    A["POST /api/login"] --> B["new LoginContext JaasDemo"]
    B --> C["DbLoginModule.login"]
    C --> D["CallbackHandler 取账号密码"]
    D --> E["DbUtil 查库认证"]
    E -->|成功| F["commit: Subject 添加<br/>UserPrincipal + RolePrincipal"]
    F --> G["授权: 遍历 Subject Principals<br/>检查 RolePrincipal"]
    G -->|含角色| H["授权通过"]
    G -->|不含| I["拒绝"]
```

**关键点**：
- 核心三件套：`LoginContext`、`LoginModule`、`CallbackHandler`。
- `Subject` 是主体，持有 Principal（身份/角色）集合。
- LoginModule 可插拔，认证逻辑与调用方解耦。
- 纯 JDK 实现（`javax.security.auth.*`），无第三方依赖。

---

### 项目 9：JDK SecurityManager（8089 `/secmgr`）

**介绍**：JDK 传统沙箱安全模型，通过 `SecurityManager` + `Permission` 对敏感操作（退出 JVM、写可执行文件等）做检查。JDK 17 已废弃（JEP 411）。

**鉴权原理**：自定义 `AuthSecurityManager` 继承 `SecurityManager`，按当前角色决定 `checkPermission`/`checkExit` 是否抛 `SecurityException`：系统管理员放行全部；普通用户禁止 `exitVM` 和写 `.exe`。登录时按查库角色设置检查策略。由于 JDK 17 全局安装 SecurityManager 会拦截应用自身的 socket/文件操作导致服务卡死，本项目**仅演示 Permission 决策逻辑**，不实际 `System.setSecurityManager()`。

```mermaid
flowchart TD
    A["登录按角色设置策略"] --> B["调用 check 接口"]
    B --> C["AuthSecurityManager<br/>isPermissionAllowed / checkExitAllowed"]
    C --> D{"当前角色 == SYS_ADMIN?"}
    D -->|是| E["放行所有 Permission"]
    D -->|否| F["检查敏感操作名<br/>exitVM / .exe"]
    F -->|敏感| G["SecurityException 拒绝"]
    F -->|普通| H["允许"]
```

**关键点**：
- JDK 17 已废弃，生产不建议再用（官方计划移除）。
- 全局安装需 JVM 参数 `-Djava.security.manager=allow`，且会干扰应用运行 → 本项目规避。
- 演示价值：理解"基于 Permission 的沙箱检查"思想。
- 关键修复：移除实际全局安装，改为纯逻辑判断避免卡死。

---

### 项目 10：JSR-250 标准注解（8090 `/jsr250`）

**介绍**：JSR-250 是 Java EE 定义的安全注解标准（`@RolesAllowed`、`@PermitAll`、`@DenyAll`），Spring Security 提供原生支持。

**鉴权原理**：配置 `@EnableGlobalMethodSecurity(jsr250Enabled = true)` 开启标准注解支持。Controller 方法用 `@RolesAllowed("SYS_ADMIN")` 声明允许角色，`@PermitAll` 表示登录即可访问。Spring Security 在方法调用前解析 JSR-250 注解，结合当前认证主体的角色做决策，不满足走 `accessDeniedHandler` 返回 403。

```mermaid
flowchart TD
    A["登录 formLogin"] --> B["SecurityContext 存角色"]
    C["调用 @RolesAllowed 方法"] --> D["方法安全拦截器解析 JSR-250 注解"]
    D --> E["取注解声明的允许角色"]
    E --> F{"当前主体角色匹配?"}
    F -->|否| G["403"]
    F -->|是| H["执行方法返回数据"]
```

**关键点**：
- 注解来自 `javax.annotation.security.*`（JDK 17 需额外引 `javax.annotation-api`）。
- `@RolesAllowed` / `@PermitAll` / `@DenyAll` 是 JCP 标准，可移植性优于框架私有注解。
- 与项目 2 的区别：这里用标准注解 + 框架实现，项目 2 是完全自定义注解 + AOP。

### 项目 11：Spring Security 方法注解 + SpEL（8091 `/method`）

**介绍**：Spring Security 最强大的方法级鉴权方式，用 `@PreAuthorize` 配合 SpEL 表达式，可表达复杂授权逻辑（角色 + 参数绑定）。

**鉴权原理**：`@EnableGlobalMethodSecurity(prePostEnabled = true)` 开启。业务 Service 方法标注 `@PreAuthorize("hasRole('SYS_ADMIN')")`、`@PreAuthorize("hasAnyRole(...)")`，甚至结合方法参数：`@PreAuthorize("#username == authentication.name or hasRole('SYS_ADMIN')")`——SpEL 表达式在方法调用前求值，可访问 `authentication` 对象和方法参数，决定能否执行。

```mermaid
flowchart TD
    A["调用被 @PreAuthorize 标注的方法"] --> B["MethodSecurityInterceptor 拦截"]
    B --> C["解析 SpEL 表达式"]
    C --> D["求值上下文:<br/>authentication + 方法参数 #xxx"]
    D --> E{"表达式结果"}
    E -->|false| F["AccessDeniedException → 403"]
    E -->|true| G["执行目标方法"]
```

**关键点**：
- `hasRole` / `hasAnyRole` 是 SpEL 内置安全表达式。
- `#username == authentication.name` 演示参数绑定：本人或管理员可访问。
- 粒度到方法级，可访问参数做数据级鉴权（如"只能查自己的订单"）。
- 与 URL 级鉴权互补，通常两者结合使用。

---

### 项目 12：Spring Security ACL 域对象（8092 `/acl`）

**介绍**：ACL（Access Control List）解决"对象实例级"权限问题——同一资源的不同实例对不同用户权限不同，是比 URL/方法更细的授权维度。

**鉴权原理**：自定义 `PermissionEvaluator`（实现 `hasPermission(Authentication, domainObject, permission)` 和按 ID 版本），注入 `MethodSecurityExpressionHandler`。Controller 用 `@PreAuthorize("hasPermission(#id, 'Document', 'READ')")` 声明。规则示例：文档所有者可读写删、系统管理员全部权限、审计管理员可读所有文档、普通用户只能读自己的。请求时框架把域对象与操作交给 Evaluator 判定。

```mermaid
flowchart TD
    A["GET /api/document/1"] --> B["@PreAuthorize hasPermission"]
    B --> C["PermissionEvaluator.hasPermission"]
    C --> D["根据 id 查域对象 Document<br/>取 owner"]
    D --> E["读取 authentication 角色"]
    E --> F{"规则判定<br/>owner/ADMIN/AUDITOR"}
    F -->|READ 且 owner 或管理员/审计| G["允许读取"]
    F -->|WRITE/DELETE 且 owner 或管理员| H["允许写"]
    F -->|否则| I["403"]
```

**关键点**：
- ACL 关注"哪个用户对哪个对象实例有何权限"，而非"能否访问某 URL"。
- 核心是 `PermissionEvaluator` 接口的两个 `hasPermission` 重载。
- 本演示用内存数据 + 简化规则；生产用 Spring Security ACL 的 `JdbcMutableAclService` + ACL 表。
- 关键修复：不要同时用 `@EnableGlobalMethodSecurity` 和 `GlobalMethodSecurityConfiguration` 子类，否则 bean 冲突。

---

### 项目 13：Apache Shiro 注解式（8093 `/shiroanno`）

**介绍**：Shiro 的注解式鉴权，用 `@RequiresRoles` / `@RequiresPermissions` 在方法上声明权限要求。

**鉴权原理**：登录走 Shiro Realm 认证。方法标注 `@RequiresRoles("SYS_ADMIN")`（默认 AND 语义）或多角色。Shiro 通过 `AuthorizationAttributeSourceAdvisor` 在方法调用前解析注解，委托 Realm 加载的角色做校验；角色不足抛 `UnauthorizedException`（`AuthorizationException` 子类）。全局异常处理器捕获后返回 403。

```mermaid
flowchart TD
    A["调用 @RequiresRoles 方法"] --> B["Shiro AOP Advisor 拦截"]
    B --> C["解析 @RequiresRoles 声明的角色"]
    C --> D["Subject.hasRole 校验<br/>Realm 加载角色"]
    D -->|不满足| E["UnauthorizedException<br/>全局处理 → 403"]
    D -->|满足| F["执行方法"]
```

**关键点**：
- `@RequiresRoles` 默认 AND（需具备全部角色），指定 `mode` 可改 OR。
- 必须有 AOP 支持（starter 已含）与 `AuthorizationAttributeSourceAdvisor`。
- 关键修复：注解鉴权异常原为 500，加全局 `@RestControllerAdvice` 映射为 403。
- 与项目 6 对比：项目 6 用 URL 过滤链，这里用方法注解。

---

### 项目 14：Apache Shiro 编程式（8094 `/shiroprog`）

**介绍**：不依赖注解或过滤链规则，直接在代码中调用 Shiro 的 `Subject` API 手动判断权限，最直观灵活。

**鉴权原理**：登录 `subject.login(...)` 后，业务方法里直接调用 `SecurityUtils.getSubject().hasRole("SYS_ADMIN")` 或 `isPermitted(...)`，根据返回值自行决定放行或返回 403。鉴权逻辑完全由开发者控制。

```mermaid
flowchart TD
    A["请求 /api/system"] --> B["Controller 方法"]
    B --> C["Subject.hasRole SYS_ADMIN"]
    C --> D{"返回 true?"}
    D -->|否| E["手动返回 403 JSON"]
    D -->|是| F["继续业务逻辑"]
```

**关键点**：
- API：`subject.hasRole(...)`、`hasRoles(...)`、`isPermitted(...)`、`checkRole(...)`（后者直接抛异常）。
- 优点：灵活，权限判断可嵌入任意业务分支。
- 缺点：鉴权代码散落在业务中，维护成本高于注解/过滤链。
- 适合动态、复杂的权限判定场景。

---

### 项目 15：策略模式 + 表达式规则引擎（8095 `/policy`）

**介绍**：用设计模式（策略模式）自己实现一套可插拔的鉴权规则引擎，展示"不依赖框架如何组织复杂权限逻辑"。

**鉴权原理**：定义 `AuthPolicy` 策略接口（`decide(AuthContext)`），实现 RBAC 角色策略（按 resource 判断允许角色）与 Owner 所有者策略（所有者或管理员可写）。`PolicyEngine` 组合所有策略，任一策略通过即授权（OR 组合）。`AuthContext` 封装用户名、角色、资源、操作。`decide` 接口先认证再把上下文交给引擎评估。

```mermaid
flowchart TD
    A["POST 认证 + decide 参数"] --> B["DbUtil 查库认证"]
    B --> C["构造 AuthContext<br/>用户/角色/资源/操作"]
    C --> D["PolicyEngine.evaluate"]
    D --> E["遍历策略列表"]
    E --> F["RolePolicy.decide RBAC"]
    E --> G["OwnerPolicy.decide 所有者"]
    F --> H{"任一通过?"}
    G --> H
    H -->|是| I["授权通过 matchedPolicy"]
    H -->|否| J["拒绝"]
```

**关键点**：
- 策略模式：新增规则只需加一个 `AuthPolicy` 实现，符合开闭原则。
- `AuthContext` 统一承载鉴权要素，策略无状态、易测试。
- OR 组合：任一策略放行；可改为 AND 或加权决策。
- 是"表达式/策略模式"这一类的自定义实现代表。

### 项目 16：Casbin 策略引擎（8096 `/casbin`）

**介绍**：Casbin 是强大的开源访问控制框架，支持 RBAC、ABAC 等多种模型，通过 model 配置文件描述权限逻辑，策略与代码完全解耦。

**鉴权原理**：用 `model.conf` 定义请求（`r = sub, obj, act`）、策略（`p = sub, obj, act`）、角色继承（`g = _, _`）、匹配器（`m = g(r.sub,p.sub) && r.obj==p.obj && r.act==p.act`）与 effect。启动时用 `Model.loadModelFromText` 加载 model（内联避免 jar 内文件路径问题），用 `addGroupingPolicy` 建立"用户→角色"映射、`addPolicy` 建立"角色→资源→操作"策略。`enforce(username, resource, action)` 按 matcher 求值返回是否允许。

```mermaid
flowchart TD
    A["/api/check?username=admin&resource=system&action=write"] --> B["CasbinEnforcer.enforce sub,obj,act"]
    B --> C["加载 model matcher<br/>g r.sub,p.sub && r.obj==p.obj && r.act==p.act"]
    C --> D["g 角色继承: admin → SYS_ADMIN"]
    D --> E["匹配 policy: SYS_ADMIN, system, write"]
    E --> F{"匹配成功?"}
    F -->|是| G["允许 granted=true"]
    F -->|否| H["拒绝"]
```

**关键点**：
- 核心是 model（matcher 表达式）与 policy（规则数据）分离。
- `g` 做角色继承，`p` 做权限声明，`e` 做效果合并。
- 关键修复：打成 fat jar 后 `model.conf` 文件路径失效，改为 `loadModelFromText` 内联加载。
- 支持 RBAC/ABAC、多租户、策略热更新，功能远比手写策略强大。

---

### 项目 17：OAuth2 / JWT Scope（8097 `/oauth2`）

**介绍**：OAuth2 资源服务器模式，演示用 Scope（权限范围）控制访问——这是开放平台/第三方授权的核心机制。

**鉴权原理**：`/api/token` 模拟授权服务器：查库成功后签发带 `scope` claim 的 JWT（不同角色不同 scope，如 SYS_ADMIN 有 `system:write audit:read ...`，普通用户只有 `profile:read`）。资源服务器用 `NimbusJwtDecoder`（对称密钥验签）校验 Bearer Token，`JwtAuthenticationConverter` 把 `scope` 转成 `SCOPE_xxx` 权限。方法上用 `@PreAuthorize("hasAuthority('SCOPE_system:write')")` 校验所需 scope，不足返回 403。

```mermaid
flowchart TD
    A["POST /api/token 登录"] --> B["DbUtil 查库"]
    B --> C["签发 JWT 含 scope claim"]
    C --> D["客户端持有 access_token"]
    E["带 Bearer Token 请求 /api/system"] --> F["OAuth2 Resource Server<br/>NimbusJwtDecoder 验签"]
    F --> G["JwtAuthenticationConverter<br/>scope → SCOPE_xxx 权限"]
    G --> H["@PreAuthorize 校验 SCOPE_system:write"]
    H -->|缺失| I["403 Scope 不足"]
    H -->|具备| J["返回数据"]
```

**关键点**：
- Scope 是 OAuth2 的权限范围，粒度比角色更细，用于限制 Token 能做什么。
- `scope` claim → `SCOPE_` 前缀权限由 Converter 完成。
- 本项目内置"模拟授权服务器"便于独立演示，生产应对接真实授权服务器（Keycloak 等）。
- 无 Token/无效 Token → 401；Token 有效但 scope 不足 → 403。

---

### 项目 18：JACC 容器鉴权（8098 `/jacc`）

**介绍**：JACC（Java Authorization Contract for Containers）是 J2EE 容器授权契约，定义容器与授权提供者的交互标准，用于 Servlet/EJB 容器的声明式安全。

**鉴权原理**：模拟 JACC Provider 的核心思想——将权限建模为"资源:操作"（`JaccPermission`），维护"角色→权限集"的映射。`AuthContext`/Provider 在容器调用受保护资源前，调用 `checkPermission(role, permission)`：系统管理员拥有全部权限，审计管理员可读审计资源，普通用户仅个人资源。`Permission.implies` 判断权限包含关系，决定是否放行。

```mermaid
flowchart TD
    A["/api/check?username&resource&action"] --> B["DbUtil 查库得角色"]
    B --> C["构造 JaccPermission<br/>resource:action"]
    C --> D["JaccPolicyProvider.checkPermission role, perm"]
    D --> E["角色→权限集映射判定"]
    E -->|contains/implies| F["授权通过 granted=true"]
    E -->|否则| G["拒绝"]
```

**关键点**：
- JACC 关注容器级声明式授权，是 Java EE 安全体系的一部分。
- `Permission.implies` 是 Java 安全权限判定的核心方法。
- 本演示用简化模型展示"角色→权限集"的授权决策思想。
- 与 ACL 区别：JACC 偏容器/规范层，ACL 偏业务对象实例层。

---

### 项目 19：Keycloak 外部 IdP（8099 `/keycloak`）

**介绍**：Keycloak 是主流的开源身份提供商（IdP），实现 SSO 单点登录与集中身份管理。本项目以资源服务器模式演示校验外部 IdP 签发的 Token。

**鉴权原理**：`/api/token` 模拟外部 IdP：查库后签发带 `realm_access.roles`（Keycloak 的 realm 角色声明）和 `iss`（issuer）的 JWT。资源服务器用 JwtDecoder 验签，`JwtAuthenticationConverter` 从 `realm_access.roles` 提取角色并转成 `ROLE_xxx` 权限。方法用 `@PreAuthorize("hasRole('SYS_ADMIN')")` 校验 realm 角色。

```mermaid
flowchart TD
    A["POST /api/token 模拟 IdP"] --> B["DbUtil 查库"]
    B --> C["签发 JWT<br/>realm_access.roles + iss"]
    D["带 Bearer Token 请求"] --> E["资源服务器 JwtDecoder 验签"]
    E --> F["Converter 提取 realm_access.roles → ROLE_xxx"]
    F --> G["@PreAuthorize hasRole 校验"]
    G -->|不足| H["403"]
    G -->|通过| I["返回数据"]
```

**关键点**：
- IdP 集中管理身份，业务系统作为资源服务器只负责验 Token + 授权。
- Keycloak 的 `realm_access.roles` 是其标准角色声明格式。
- SSO 价值：一次登录访问多个系统；角色变更在 IdP 统一维护。
- 本项目内置模拟签发便于独立演示，生产部署真实 Keycloak 并配置 realm/public key。

---

### 项目 20：原生 Servlet + 配置文件驱动鉴权（8100 `/nativeconfig`）

**介绍**：同样是原生 Servlet 规范实现，但把"哪个 URL 允许哪个角色"从 Java 代码移到配置文件 `auth-rules.properties`。Servlet / Filter 通过 `@WebServlet` / `@WebFilter` + `@ServletComponentScan` 注册，**全项目没有 `@Bean` 方法**；改权限只需改配置，不用改代码、不用重新编译。

**鉴权原理**：应用启动时 `AuthRuleConfig` 一次性加载 `classpath:auth-rules.properties`（可被外部文件覆盖），解析成 `URL 前缀 → 允许角色集合` 的内存规则并按长度倒序排列（最长前缀优先）。`ConfigAuthFilter` 拦截 `/*`，每次请求依次：①公开路径（首页、`/api/config`、登录/退出）直接放行；②按路径匹配配置规则，未命中则按 `auth.default.action` 决定放行或 403；③查 `HttpSession.LOGIN_USER` 判断登录，未登录返回 401；④查配置角色集合是否包含当前 `ROLE_CODE`，不匹配返回 403；⑤放行到目标 Servlet。登录仍由原生 `LoginServlet` 查 MySQL 并写 Session。

**配置文件**（`src/main/resources/auth-rules.properties`）：

```properties
auth.login.path=/api/login
auth.logout.path=/api/logout
auth.public.paths=/,/index.html,/favicon.ico,/api/config
auth.default.action=allow
auth.rule./api/profile=*
auth.rule./api/admin=SYS_ADMIN
auth.rule./api/audit=AUDIT_ADMIN
auth.rule./api/security=SECURITY_ADMIN
```

外部覆盖（不重新编译）：

```bash
java -Dauth.config.file=D:/my-rules.properties -jar 20-native-servlet-config/target/20-native-servlet-config-1.0.0.jar
# 或先 set AUTH_CONFIG_FILE=D:/my-rules.properties 再启动
```

```mermaid
flowchart TD
    A["请求任意 URL"] --> B["ConfigAuthFilter @WebFilter 拦截 /*"]
    B --> C{"公开路径?"}
    C -->|是| Z["放行"]
    C -->|否| D["AuthRuleConfig 最长前缀匹配"]
    D --> E{"匹配到规则?"}
    E -->|否| F{"default.action"}
    F -->|allow| Z
    F -->|deny| G["403 拒绝"]
    E -->|是| H{"Session 有 LOGIN_USER?"}
    H -->|否| I["401 未登录"]
    H -->|是| J{"ROLE_CODE 在允许集合?"}
    J -->|否| G
    J -->|是| Z
    Z --> K["@WebServlet 目标 Servlet 返回结果"]
```

**关键点**：
- 注册方式：`@WebServlet` / `@WebFilter` + 启动类 `@ServletComponentScan`，由 Servlet 容器直接加载，**没有 `@Bean`**。
- 权限数据只有一处：配置文件；`ConfigAuthFilter` 不认识任何具体角色编码或业务 URL。
- 匹配采用"最长前缀优先"，`auth.rule./api/admin/detail` 不会被 `auth.rule./api/admin` 抢先命中。
- `auth.default.action=deny` 实现白名单模式，`allow` 实现黑名单模式。
- 登录/退出路径由 `AuthRuleConfig` 自动加入公开集合，避免过滤器拦截登录自身。
- `/api/config` 公开接口回显当前生效规则，首页可直接展示"配置驱动"效果。
- 实测：外部规则文件把 `/api/audit` 改为 `SYS_ADMIN` 且设 `default.action=deny` 后，admin 访问该接口变 200、未配置路径变 403，全程未改 Java 代码。

---

## 七、鉴权方式横向对比

| 类别 | 项目 | 状态管理 | 鉴权粒度 | 典型场景 |
|------|------|----------|----------|----------|
| 自定义 | 原生 Servlet+Filter | Session | URL | 理解底层原理 |
| 自定义/配置 | 原生 Servlet+配置文件规则 | Session | URL（配置化） | 权限频繁调整、免重编译 |
| 自定义 | 注解+AOP / Interceptor | Session | 方法 / URL | 轻量自定义需求 |
| JDK 原生 | JAAS / SecurityManager / JSR-250 | Subject / Permission | Principal / 注解 | JDK 标准能力 |
| 框架 | Spring Security / Shiro / Sa-Token | Session | URL / 方法 | 企业主流方案 |
| 无状态 | JWT / OAuth2 Scope / Keycloak | Token | 方法 / Scope | 前后端分离、分布式、SSO |
| 高级 | 方法注解+SpEL / ACL | Session | 方法 / 对象实例 | 复杂细粒度授权 |
| 策略引擎 | Casbin / 策略模式 / JACC | 策略模型 | 资源 / 域对象 | 灵活可配置的权限模型 |

## 八、说明与踩坑记录

- 密码均为明文 `123456`（演示用途），生产环境请使用 BCrypt 等加盐哈希。
- 端口 8081~8100 已错开，每个项目可独立启动；未登录统一 401，越权统一 403。
- **项目 20**：`Filter` 若拦截 `/*`，必须把登录/退出接口加入公开路径，否则登录请求会先被自己拦截；`auth.default.action` 是字符串 `allow`/`deny`，不能按布尔值解析。
- **项目 9**：JDK 17 已废弃 SecurityManager，全局安装会干扰应用运行，仅演示 Permission 决策逻辑。
- **项目 19**：以资源服务器模式模拟外部 IdP，未部署独立 Keycloak 服务器。
- 验证中修复的典型问题：AOP 切点参数绑定 null、Shiro 302 重定向改 JSON、Sa-Token 角色加载、ACL bean 冲突、Casbin jar 内模型路径、SecurityManager 卡死、Shiro 注解异常 500。

## 九、实测验证结果（20 个项目全部通过）

| # | 项目 | 首页 | 未登录 | 登录/授权 | 越权 |
|---|------|------|--------|-----------|------|
| 1 | 原生 Servlet+Filter | 200 | 401 ✓ | ✓ | ✓ |
| 2 | 注解+AOP | 200 | 401 ✓ | ✓ | ✓ |
| 3 | Interceptor | 200 | 401 ✓ | ✓ | ✓ |
| 4 | Spring Security | 200 | 401 ✓ | ✓ | ✓ |
| 5 | Security+JWT | 200 | 401 ✓ | ✓ | ✓ |
| 6 | Shiro Realm | 200 | 401 ✓ | ✓ | ✓ |
| 7 | Sa-Token | 200 | 401 ✓ | ✓ | ✓ |
| 8 | JAAS | 200 | — | ✓ | ✓ |
| 9 | SecurityManager | 200 | — | ✓ | ✓ |
| 10 | JSR-250 | 200 | 401 ✓ | ✓ | ✓ |
| 11 | 方法注解+SpEL | 200 | 401 ✓ | ✓ | ✓ |
| 12 | ACL 域对象 | 200 | 401 ✓ | ✓ | ✓ |
| 13 | Shiro 注解式 | 200 | 401 ✓ | ✓ | ✓ |
| 14 | Shiro 编程式 | 200 | 401 ✓ | ✓ | ✓ |
| 15 | 策略模式 | 200 | — | ✓ | ✓ |
| 16 | Casbin | 200 | — | ✓ | ✓ |
| 17 | OAuth2 Scope | 200 | 401 ✓ | ✓ | ✓ |
| 18 | JACC | 200 | — | ✓ | ✓ |
| 19 | Keycloak IdP | 200 | 401 ✓ | ✓ | ✓ |
| 20 | 原生 Servlet+配置 | 200 | 401 ✓ | ✓ | ✓（含外部配置覆盖） |

> "—" 表示该方式采用参数化认证/决策接口，无独立"未登录拦截"步骤，其拒绝路径已在越权测试中覆盖。
