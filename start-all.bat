@echo off
chcp 65001 >nul
setlocal
set JAVA_HOME=D:\java
set PATH=%JAVA_HOME%\bin;%PATH%
set MVN=D:\apache-maven-3.8.1\bin\mvn.cmd
set ROOT=%~dp0

echo ============================================
echo   Java 鉴权方式大全 - 一键启动全部 20 个项目
echo ============================================
echo.

echo [0/2] 检查/初始化数据库...
if exist "D:\phpstudy_pro\Extensions\MySQL5.7.26\bin\mysql.exe" (
  "D:\phpstudy_pro\Extensions\MySQL5.7.26\bin\mysql.exe" -uroot -p123456 < "%ROOT%sql\init.sql" >nul 2>&1
  echo   数据库初始化完成
)

echo [1/2] 编译全部项目（如已编译可跳过）...
call "%MVN%" -q -f "%ROOT%pom.xml" package -DskipTests
if errorlevel 1 (
  echo   编译失败，请检查 Maven 配置
  pause
  exit /b 1
)
echo   编译完成

echo [2/2] 启动 20 个项目（每个独立窗口）...
start "01-native-servlet :8081"   cmd /c "java -jar "%ROOT%01-native-servlet\target\01-native-servlet-1.0.0.jar" & pause"
start "02-annotation-aop :8082"   cmd /c "java -jar "%ROOT%02-annotation-aop\target\02-annotation-aop-1.0.0.jar" & pause"
start "03-interceptor :8083"      cmd /c "java -jar "%ROOT%03-interceptor\target\03-interceptor-1.0.0.jar" & pause"
start "04-spring-security :8084"  cmd /c "java -jar "%ROOT%04-spring-security\target\04-spring-security-1.0.0.jar" & pause"
start "05-spring-security-jwt :8085" cmd /c "java -jar "%ROOT%05-spring-security-jwt\target\05-spring-security-jwt-1.0.0.jar" & pause"
start "06-shiro :8086"            cmd /c "java -jar "%ROOT%06-shiro\target\06-shiro-1.0.0.jar" & pause"
start "07-sa-token :8087"         cmd /c "java -jar "%ROOT%07-sa-token\target\07-sa-token-1.0.0.jar" & pause"
start "08-jaas :8088"             cmd /c "java -jar "%ROOT%08-jaas\target\08-jaas-1.0.0.jar" & pause"
start "09-securitymanager :8089"  cmd /c "java -jar "%ROOT%09-securitymanager\target\09-securitymanager-1.0.0.jar" & pause"
start "10-jsr250 :8090"           cmd /c "java -jar "%ROOT%10-jsr250\target\10-jsr250-1.0.0.jar" & pause"
start "11-security-method :8091"  cmd /c "java -jar "%ROOT%11-security-method\target\11-security-method-1.0.0.jar" & pause"
start "12-security-acl :8092"     cmd /c "java -jar "%ROOT%12-security-acl\target\12-security-acl-1.0.0.jar" & pause"
start "13-shiro-annotation :8093" cmd /c "java -jar "%ROOT%13-shiro-annotation\target\13-shiro-annotation-1.0.0.jar" & pause"
start "14-shiro-programmatic :8094" cmd /c "java -jar "%ROOT%14-shiro-programmatic\target\14-shiro-programmatic-1.0.0.jar" & pause"
start "15-policy-pattern :8095"   cmd /c "java -jar "%ROOT%15-policy-pattern\target\15-policy-pattern-1.0.0.jar" & pause"
start "16-casbin :8096"           cmd /c "java -jar "%ROOT%16-casbin\target\16-casbin-1.0.0.jar" & pause"
start "17-oauth2-scope :8097"     cmd /c "java -jar "%ROOT%17-oauth2-scope\target\17-oauth2-scope-1.0.0.jar" & pause"
start "18-jacc :8098"             cmd /c "java -jar "%ROOT%18-jacc\target\18-jacc-1.0.0.jar" & pause"
start "19-keycloak :8099"         cmd /c "java -jar "%ROOT%19-keycloak\target\19-keycloak-1.0.0.jar" & pause"
start "20-native-servlet-config :8100" cmd /c "java -jar "%ROOT%20-native-servlet-config\target\20-native-servlet-config-1.0.0.jar" & pause"

echo.
echo 全部启动完成！端口 8081~8099 对应项目 1~19，项目20 使用 8100，访问路径见 README.md
echo 首页示例: http://localhost:8081/native/index.html
echo.
echo 测试账号: admin / auditor / security / user  密码均为 123456
pause
