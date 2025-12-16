# 📋 系统概述
### 这是一个基于Java Web的图书借阅管理系统，采用MVC架构模式，实现了用户注册登录、图书查询（按书名/作者/分类）、借阅预约、续借申请、借阅记录查询、押金、逾期罚金、损坏/丢失赔偿；管理员管理图书（增删改查）、处理借阅/续借、统计借阅数据等功能。

# 🚀 运行环境要求
开发工具
### • IDE: Intellij IDEA 2025.1
### • JDK版本: JDK 1.8.0_281 或更高
### • Web服务器: Apache Tomcat 9.0.50
### • 数据库: MySQL 8.0.28

# 技术栈
### • 前端: JSP + HTML + CSS + JavaScript
### • 后端: Java Servlet + JDBC
### • 数据库: MySQL
### • 架构模式: MVC


# 🔧 安装部署步骤
## 1. 环境准备
### 安装JDK 1.8+ 并配置JAVA_HOME环境变量
### 安装Intellij IDEA
### 安装Apache Tomcat 9.0+
### 安装MySQL 8.0+

## 2. 数据库配置
### -- 创建数据库
CREATE DATABASE onlinebooking_db DEFAULT CHARACTER SET utf8mb4;
### -- 使用数据库
USE onlinebooking_db;
### -- 导入数据库脚本（项目根目录下的onlinebooking.sql文件）
### -- source /path/to/onlinebooking.sql

## 3. 数据库配置文件
### 在src/main/java/com/library/dao/DBUtil.java中配置数据库连接：
### // 修改以下配置
#### private static final String URL = "jdbc:mysql://localhost:3306/onlinebooking_db?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
#### private static final String USERNAME = "your_username";  // 改为你的MySQL用户名
#### private static final String PASSWORD = "your_password";  // 改为你的MySQL密码

## 4. 项目导入
### 打开IntelliJ IDEA
### File → Import → Existing Projects into Workspace
### 选择项目文件夹
### 配置Tomcat服务器

# 👥 测试账号
## 普通用户
### • 用户名: 张三
### • 密码: 123456
### • 权限: 可浏览图书、借阅图书、查看个人借阅记录

## 管理员
### • 用户名: admin
### • 密码: admin123
### • 权限: 拥有所有权限，包括用户管理、图书管理、借阅管理

# 🎯 主要功能
## 用户端功能
### • ✅ 用户注册/登录
### • ✅ 图书浏览与搜索
### • ✅ 图书借阅/归还/续借
### • ✅ 图书预约
### • ✅ 个人借阅记录查询
### • ✅ 账户余额查看与充值

## 管理端功能
### • ✅ 用户管理（增删改查）
### • ✅ 图书管理（增删改查）
### • ✅ 借阅管理（强制归还）
### • ✅ 预约管理
### • ✅ 系统数据统计
### • ✅ 财务管理

# 📁 数据库表结构
### user (用户表)
### book (图书表)
### borrow (借阅表)
### reservation (预约表)
### finance (财务表)
