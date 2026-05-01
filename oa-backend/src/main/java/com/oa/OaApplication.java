package com.oa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * OA系统启动类
 */
@SpringBootApplication
@EnableCaching
@EnableTransactionManagement
@MapperScan("com.oa.mapper")
public class OaApplication {
    public static void main(String[] args) {
        SpringApplication.run(OaApplication.class, args);
        System.out.println("==========================================");
        System.out.println("    OA系统启动成功！");
        System.out.println("    访问地址: http://localhost:8080/api");
        System.out.println("==========================================");
    }
}
