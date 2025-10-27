# Dify MCP Server SSE集成项目 - 开发任务清单

## 需求概述
基于CSDN博客文章，实现一个Java Spring Boot MCP Server，通过SSE协议与Dify进行通信，提供课程列表查询功能。

## 技术方案
- **技术栈**：Java 21 + Spring Boot + Spring AI MCP + WebFlux
- **核心功能**：
  - MCP Server端点开发
  - SSE协议支持
  - 课程列表工具服务
  - Dify集成配置

## 开发任务
### 前置工作
- [x] 创建Spring Boot项目结构
- [x] 配置pom.xml依赖
- [x] 创建应用配置文件

### 功能开发
- [x] 创建课程实体类Coures
- [x] 实现CourseService服务类
- [x] 配置MCP工具注册
- [x] 创建主启动类
- [x] 新增文件读取功能（mcp_review_image工具）
- [x] 测试MCP Server运行

### 文档和配置
- [x] 创建Dify集成配置说明
- [x] 创建项目README文档

## 操作记录
- [10:28] ✅ 开始：创建项目任务清单
- [10:29] ✅ 完成：创建完整的Spring Boot MCP Server项目结构
- [10:30] ✅ 完成：实现所有核心功能类和配置文件
- [10:31] ✅ 完成：创建Dify集成配置指南