package com.blindbox;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 手办盲盒销售系统启动类
 * 使用 @MapperScan 注解扫描 Mapper 接口所在的包，避免每个 Mapper 都要加 @Mapper 注解
 */
@SpringBootApplication
@MapperScan("com.blindbox.mapper")
public class BlindboxApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlindboxApplication.class, args);
    }
}
