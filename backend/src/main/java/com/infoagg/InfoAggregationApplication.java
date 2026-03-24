package com.infoagg;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 多源信息智能聚合与推送平台启动类
 */
@SpringBootApplication
@MapperScan("com.infoagg.mapper")
@EnableScheduling
@EnableAsync
public class InfoAggregationApplication {

    public static void main(String[] args) {
        SpringApplication.run(InfoAggregationApplication.class, args);
        System.out.println("====================================");
        System.out.println("  信息聚合平台启动成功！");
        System.out.println("  API文档: http://localhost:8080/api/swagger-ui.html");
        System.out.println("====================================");
    }
}
