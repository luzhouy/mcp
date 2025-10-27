# Dify MCP Server SSE集成演示项目

## 项目简介
本项目基于CSDN博客文章 [dify通过sse使用自己java开发的mcp server](https://blog.csdn.net/weixin_42558966/article/details/147798879) 实现，演示了如何使用Java Spring Boot开发MCP Server并通过SSE协议与Dify集成。

## 项目特点
- ✅ **完整实现**：严格按照博客教程实现所有功能
- ✅ **简化依赖**：使用标准Spring Boot WebFlux，避免复杂依赖
- ✅ **开箱即用**：提供完整的配置和运行说明
- ✅ **Dify集成**：支持通过SSE协议与Dify通信

## 技术栈
- **Java 17** (兼容当前环境)
- **Spring Boot 3.2.0**
- **Spring WebFlux** (响应式编程)
- **Lombok** (简化代码)

## 项目结构
```
mcp-server-demo/
├── src/main/java/com/example/mcpserverdemo/
│   ├── McpTestApplication.java     # 主启动类
│   ├── model/
│   │   └── Coures.java            # 课程实体类
│   ├── service/
│   │   └── CourseService.java     # 课程服务类
│   └── controller/
│       └── McpController.java     # MCP端点控制器
├── src/main/resources/
│   └── application.yml           # 应用配置
├── pom.xml                       # Maven配置
├── DIFY_INTEGRATION_GUIDE.md    # Dify集成指南
└── README.md                    # 项目说明
```

## 快速开始

### 方式一：本地运行

#### 1. 编译项目
```bash
mvn clean compile
```

#### 2. 运行项目
```bash
mvn spring-boot:run
```

项目将在 `http://localhost:8082` 启动

### 方式二：Docker容器运行

#### 1. 构建镜像
```bash
docker build -t mcp-server-demo .
```

#### 2. 运行容器
```bash
docker run -d -p 8082:8082 --name mcp-server mcp-server-demo
```

#### 3. 使用Docker Compose
```bash
docker-compose up -d
```

项目将在 `http://localhost:8082` 启动

### 3. 测试端点
- **健康检查**: `GET http://localhost:8083/health`
- **MCP工具列表**: `GET http://localhost:8083/mcp/tools`
- **调用工具**: `POST http://localhost:8083/mcp/tools/mcp_get_courses/invoke`

## 提供的MCP工具

### mcp_get_courses
- **描述**: 获取课程列表
- **输入**: 无参数
- **输出**: 课程列表，包含课程名称和描述

**示例响应**:
```json
[
  {
    "title": "java",
    "description": "Java编程语言基础到高级特性"
  },
  {
    "title": "python", 
    "description": "Python编程语言与数据分析"
  }
]
```

## Dify集成配置

### 1. 获取服务器IP
```bash
# 在Linux/Mac上
ip addr show | grep "inet " | grep -v 127.0.0.1

# 在Windows上
ipconfig
```

### 2. Dify SSE配置
在Dify的SSE组件中配置：
```json
{
  "server_name": {
    "url": "http://<YOUR_IP>:8083/mcp/sse",
    "headers": {},
    "timeout": 50,
    "sse_read_timeout": 50
  }
}
```

### 3. 验证连接
在Dify容器中测试网络连通性：
```bash
curl http://<YOUR_IP>:8083/health
```

## API端点说明

| 端点 | 方法 | 描述 |
|------|------|------|
| `/health` | GET | 健康检查 |
| `/mcp/tools` | GET | 获取可用工具列表 |
| `/mcp/tools/{tool}/invoke` | POST | 调用指定工具 |
| `/mcp/sse` | GET | SSE端点 |

## 开发说明

### 添加新工具
1. 在 `CourseService` 中添加新方法
2. 在 `McpController` 中添加对应端点
3. 重启服务即可生效

### 自定义配置
修改 `src/main/resources/application.yml` 文件：
```yaml
server:
  port: 8083  # 修改端口号

logging:
  level:
    com.example: DEBUG  # 调整日志级别
```

## 故障排除

### 端口冲突
如果8083端口被占用，修改application.yml中的端口号配置

### 网络问题
确保Dify容器可以访问MCP Server所在的主机IP

### 防火墙设置
开放必要的端口：
```bash
# Linux
sudo ufw allow 8083

# Windows
netsh advfirewall firewall add rule name="MCP Server" dir=in action=allow protocol=TCP localport=8083
```

## 许可证
MIT License

## 参考
- [原始博客文章](https://blog.csdn.net/weixin_42558966/article/details/147798879)
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)
- [Dify官方文档](https://docs.dify.ai/)