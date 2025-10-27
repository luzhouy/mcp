# Dify MCP Server SSE集成配置指南

## 项目概述
本项目基于Spring Boot实现了MCP (Model Context Protocol) Server，通过SSE (Server-Sent Events) 协议与Dify进行通信。

## 项目结构
```

├── src/main/java/com/example/mcpserverdemo/
│   ├── McpTestApplication.java      # 主启动类
│   ├── model/
│   │   └── Coures.java             # 课程实体类
│   └── service/
│       └── CourseService.java      # MCP服务类
├── src/main/resources/
│   └── application.yml            # 应用配置
├── pom.xml                        # Maven配置
└── DIFY_INTEGRATION_GUIDE.md      # 本配置指南

## 功能特性
- 提供课程列表查询功能
- 支持MCP协议标准
- 通过SSE协议与Dify通信
- 基于Spring AI框架

## 运行项目

### 1. 编译项目
```bash
mvn clean compile
```

### 2. 运行项目
```bash
mvn spring-boot:run
```

项目将在 http://localhost:8083 启动

### 3. 验证MCP Server
访问 http://localhost:8083/sse 验证SSE端点是否正常工作

## Dify集成配置

### 1. 安装Dify
使用Docker安装Dify：
```bash
git clone https://github.com/langgenius/dify.git
cd dify/docker
docker-compose up -d
```

### 2. 配置SSE组件
1. 在Dify插件市场安装 "SSE工具调用服务"
2. 点击授权，配置JSON：

```json
{
  "server_name": {
    "url": "http://<your-ip>:8083/sse",
    "headers": {},
    "timeout": 50,
    "sse_read_timeout": 50
  }
}
```

**注意：**
- 将 `<your-ip>` 替换为你的实际IP地址
- 不能使用 `127.0.0.1` 或 `localhost`，因为Dify运行在Docker容器中
- 使用局域网IP地址，如 `192.168.x.x`

### 3. 验证网络连通性
在Dify容器中测试网络连通性：
```bash
docker exec -it dify bash
curl http://<your-ip>:8083/sse
```

### 4. 创建Agent
1. 在Dify中创建新的Agent
2. 在工具列表中配置MCP工具
3. 添加 `mcp_get_courses` 工具
4. 测试调用工具获取课程列表

## 测试示例

### 1. 启动MCP Server
```bash
mvn spring-boot:run
```

### 2. 预期输出
```
2024-10-27 10:30:00.000 [main] INFO  com.example.mcpserverdemo.McpTestApplication - Started McpTestApplication in 3.5 seconds
2024-10-27 10:30:00.001 [main] INFO  com.example.mcpserverdemo.service.CourseService - 初始化课程数据...
2024-10-27 10:30:00.002 [main] INFO  com.example.mcpserverdemo.service.CourseService - 课程数据初始化完成，共8门课程
```

### 3. Dify测试
在Dify Agent中输入：
```
请帮我获取课程列表
```

预期回复：
```
根据查询结果，当前有以下课程：
1. java - Java编程语言基础到高级特性
2. python - Python编程语言与数据分析
3. c++ - C++面向对象编程
4. c - C语言系统编程
5. go - Go语言并发编程
6. javascript - JavaScript前端开发
7. php - PHP Web开发
8. ruby - Ruby脚本编程
```

## 故障排除

### 1. 端口冲突
如果8083端口被占用，修改 `application.yml` 中的端口配置

### 2. 网络问题
- 确保防火墙允许8083端口
- 检查Dify容器网络配置
- 使用 `docker network ls` 查看网络设置

### 3. 工具未显示
- 检查MCP Server日志
- 确认SSE端点正常响应
- 验证Dify配置中的URL是否正确

## 扩展开发

### 添加新工具
在 `CourseService.java` 中添加新的 `@Tool` 注解方法：
```java
@Tool(name = "new_tool", description = "新工具描述")
public ReturnType newToolMethod(Parameters...) {
    // 实现逻辑
}
```

### 添加新实体
在 `model` 包下创建新的实体类，并在服务类中使用

## 参考链接
- 原始博客：https://blog.csdn.net/weixin_42558966/article/details/147798879
- Spring AI MCP文档：https://docs.spring.io/spring-ai/reference/api/mcp.html
- Dify官方文档：https://docs.dify.ai/