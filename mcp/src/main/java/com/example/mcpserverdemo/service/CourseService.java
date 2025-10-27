package com.example.mcpserverdemo.service;

import com.example.mcpserverdemo.model.Coures;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class CourseService {
    
    private List<Coures> couresList = new ArrayList<>();
    
    public List<Coures> getCouresList() {
        log.info("调用mcp_get_courses工具，返回课程列表");
        return couresList;
    }
    
    @PostConstruct
    public void init() {
        log.info("初始化课程数据...");
        couresList.addAll(List.of(
            new Coures("java", "Java编程语言基础到高级特性"),
            new Coures("python", "Python编程语言与数据分析"),
            new Coures("c++", "C++面向对象编程"),
            new Coures("c", "C语言系统编程"),
            new Coures("go", "Go语言并发编程"),
            new Coures("javascript", "JavaScript前端开发"),
            new Coures("php", "PHP Web开发"),
            new Coures("ruby", "Ruby脚本编程")
        ));
        log.info("课程数据初始化完成，共{}门课程", couresList.size());
    }
}