package com.campus.errand;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 校园跑腿服务系统启动类
 */
@EnableScheduling
@MapperScan("com.campus.errand.mapper")
@SpringBootApplication
public class CampusErrandApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusErrandApplication.class, args);
        System.out.println("校园跑腿服务系统后端启动成功：http://localhost:8080");
    }
}
