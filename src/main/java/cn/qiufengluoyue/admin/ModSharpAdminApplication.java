package cn.qiufengluoyue.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("cn.qiufengluoyue.admin.mapper")
public class ModSharpAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModSharpAdminApplication.class, args);
    }
}
