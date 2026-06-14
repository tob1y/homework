# 班级考勤管理系统

## 项目简介

班级考勤管理系统是一个基于 Spring Boot 开发的 Web 应用，用于管理学生考勤记录。适用于西南财经大学 **JAVA EE 开发实践** 课程综合作品（方案 A：课堂考勤打卡）。

## 技术栈

- **后端**：Spring Boot 3.2, Spring Security, Spring Data JPA
- **前端**：Thymeleaf, Bootstrap 5
- **数据库**：MySQL 8.0
- **构建工具**：Maven

## 功能特性

- 用户登录与权限管理（管理员/教师/学生）
- 学生信息管理（CRUD、搜索、分页）
- 考勤打卡功能（自动判断迟到）
- 考勤记录查询与筛选
- 出勤统计

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 安装步骤

1. **创建数据库**

```bash
mysql -u root -p < sql/init.sql
```

2. **修改数据库配置**

编辑 `src/main/resources/application.yml`，修改数据库用户名和密码：

```yaml
spring:
  datasource:
    username: root
    password: 你的密码
```

3. **运行项目**

**方式一：开发模式（无需 MySQL，适合本地快速测试）**

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

或直接双击 `run.cmd`

**方式二：MySQL 模式（方案 A 提交请用此模式）**

```bash
mvn spring-boot:run
```

或打包后运行：

```bash
mvn clean package -DskipTests
java -jar target/attendance-system-1.0.0.jar
```

4. **访问系统**

浏览器打开：http://localhost:8080

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 学生 | 2023001 | 123456 |
| 学生 | 2023002 | 123456 |
| 教师 | teacher | 123456 |
| 管理员 | admin | 123456 |

### 预置课程

- **JAVA EE 开发实践** — I104，周二 08:00-09:40
- Java程序设计 — A201，周三 10:00-11:40

## 方案 A 提交指南

### 1. 课程信息示例

> 第16周，周二 1-2 节，I104，JAVA EE 开发实践课程

### 2. 课堂打卡流程

1. 启动 MySQL 和项目
2. 用学生账号 `2023001` 登录
3. 进入「考勤打卡」→ 选择「JAVA EE 开发实践」→ 提交
4. 拍摄 2-3 张课堂操作照片

### 3. 数据库截图

在 MySQL 中执行：

```sql
USE attendance;
SELECT a.id, s.student_no, s.name, c.name AS course_name,
       a.check_in_time, a.status, a.remark
FROM attendance a
JOIN student s ON a.student_id = s.id
JOIN course c ON a.course_id = c.id
ORDER BY a.check_in_time DESC;
```

## 联系方式

- 课程：JAVA EE 开发实践
- 教师：zhouf_t@swufe.edu.cn
