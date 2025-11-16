package com.car;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 车辆保养维修记录系统启动类
 *
 * @author Car System
 * @since 2025-10-16
 */
@SpringBootApplication
@MapperScan("com.car.mapper")
public class CarSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarSystemApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("车辆保养维修记录系统启动成功！");
        System.out.println("接口文档地址: http://localhost:8080/api/doc.html");
        System.out.println("========================================\n");
    }
}

