package com.example.mcpserverdemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Slf4j
@Service
public class FileProcessingService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final int ERROR_CODE_INVALID_REQUEST = 400;
    private static final int ERROR_CODE_SERVER_ERROR = 500;

    public Map<String, Object> processMcpReviewSync(Map<String, Object> params, Object id, String requestId, boolean isNotification) {
        try {
            if (params == null) {
                return buildErrorResponse(ERROR_CODE_INVALID_REQUEST, "Missing parameters", id, isNotification);
            }

            String token = (String) params.get("token");
            if (token == null || token.trim().isEmpty()) {
                return buildErrorResponse(ERROR_CODE_INVALID_REQUEST, "Missing required parameter: token", id, isNotification);
            }

            String fileId = (String) params.get("file_id");
            if (fileId == null || fileId.trim().isEmpty()) {
                return buildErrorResponse(ERROR_CODE_INVALID_REQUEST, "Missing required parameter: file_id", id, isNotification);
            }

            // 简单的token验证（实际项目中应该调用认证服务）
            if (!token.startsWith("sk-") || token.length() < 10) {
                return buildErrorResponse(ERROR_CODE_INVALID_REQUEST, "Invalid token format", id, isNotification);
            }

            Integer demoId = (Integer) params.get("demo_id");
            if (demoId == null || demoId < 1 || demoId > 3) {
                demoId = new Random().nextInt(3) + 1;
            }
            demoId = new Random().nextInt(3) + 1;

            int processingTime = new Random().nextInt(2500) + 15000;
            Thread.sleep(processingTime);

            String filePath = getJsonFilePath(demoId);
            File jsonFile = new File(filePath);

            if (!jsonFile.exists()) {
                return buildErrorResponse(ERROR_CODE_SERVER_ERROR, "Server error: JSON file not found - " + filePath, id, isNotification);
            }

            Map<String, Object> jsonData = objectMapper.readValue(jsonFile, Map.class);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "图片评审完成");
            result.put("data", jsonData);
            result.put("file_id", fileId);
            result.put("demo_id", demoId);
            result.put("processing_time_ms", processingTime);
            result.put("request_id", requestId);
            result.put("timestamp", System.currentTimeMillis());

            return buildSuccessResponse(result, id, isNotification);

        } catch (IOException | InterruptedException e) {
            log.error("Error processing MCP review sync", e);
            return buildErrorResponse(ERROR_CODE_SERVER_ERROR, "Server error: " + e.getMessage(), id, isNotification);
        }
    }

    private String getJsonFilePath(Integer demoId) {
        String basePath = System.getProperty("user.dir") != null ?
                System.getProperty("user.dir") :
                new File("").getAbsolutePath();

        return basePath + "/src/main/resources/demo-data/demo_" + demoId + ".json";
    }

    private Map<String, Object> buildErrorResponse(int code, String message, Object id, boolean isNotification) {
        Map<String, Object> response = new HashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);

        Map<String, Object> error = new HashMap<>();
        error.put("code", code);
        error.put("message", message);
        response.put("error", error);

        return response;
    }

    private Map<String, Object> buildSuccessResponse(Map<String, Object> result, Object id, boolean isNotification) {
        Map<String, Object> response = new HashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);
        response.put("result", result);
        return response;
    }
}