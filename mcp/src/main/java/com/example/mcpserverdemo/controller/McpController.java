package com.example.mcpserverdemo.controller;

import com.example.mcpserverdemo.model.Coures;
import com.example.mcpserverdemo.service.CourseService;
import com.example.mcpserverdemo.service.FileProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class McpController {

    private final CourseService courseService;
    private final FileProcessingService fileProcessingService;

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sseEndpoint() {
        log.info("SSE endpoint connected");
        return Flux.interval(Duration.ofSeconds(30))
                .map(sequence -> "data: " + "{\"type\":\"keepalive\",\"timestamp\":\"" + System.currentTimeMillis() + "\"}\n\n");
    }

    @PostMapping("/tools/list")
    public Mono<Map<String, Object>> listTools() {
        log.info("Listing available tools");
        return Mono.just(Map.of(
                "tools", List.of(
                        Map.of(
                                "name", "mcp_get_courses",
                                "description", "获取课程列表",
                                "inputSchema", Map.of(
                                        "type", "object",
                                        "properties", Map.of()
                                )
                        ),
                        Map.of(
                                "name", "mcp_review_image",
                                "description", "读取并返回图片评审数据",
                                "inputSchema", Map.of(
                                        "type", "object",
                                        "properties", Map.of(
                                                "token", Map.of(
                                                        "type", "string",
                                                        "description", "访问令牌"
                                                ),
                                                "file_id", Map.of(
                                                        "type", "string",
                                                        "description", "文件ID"
                                                ),
                                                "demo_id", Map.of(
                                                        "type", "integer",
                                                        "description", "演示数据ID (1-3)，可选"
                                                )
                                        ),
                                        "required", List.of("token", "file_id")
                                )
                        )
                )
        ));
    }

    @PostMapping("/tools/call")
    public Mono<Map<String, Object>> callTool(@RequestBody Map<String, Object> request) {
        log.info("Calling tool with request: {}", request);

        String toolName = (String) request.get("name");

        if ("mcp_get_courses".equals(toolName)) {
            List<Coures> courses = courseService.getCouresList();
            return Mono.just(Map.of(
                    "content", List.of(
                            Map.of(
                                    "type", "text",
                                    "text", courses.toString()
                            )
                    )
            ));
        }

        if ("mcp_review_image".equals(toolName)) {
            Map<String, Object> arguments = (Map<String, Object>) request.get("arguments");
            String requestId = (String) request.get("requestId");
            boolean isNotification = Boolean.TRUE.equals(request.get("isNotification"));

            try {
                Map<String, Object> result = fileProcessingService.processMcpReviewSync(
                        arguments,
                        request.get("id"),
                        requestId,
                        isNotification
                );
                return Mono.just(result);
            } catch (Exception e) {
                log.error("Error processing image review", e);
                return Mono.just(Map.of(
                        "error", "Failed to process image review: " + e.getMessage()
                ));
            }
        }

        return Mono.just(Map.of(
                "error", "Tool not found: " + toolName
        ));
    }

    @GetMapping("/health")
    public Mono<Map<String, String>> health() {
        return Mono.just(Map.of(
                "status", "UP",
                "service", "MCP Server",
                "version", "1.0.0"
        ));
    }
}