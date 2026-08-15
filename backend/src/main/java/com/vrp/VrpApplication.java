package com.vrp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class VrpApplication {

    public static void main(String[] args) {
        SpringApplication.run(VrpApplication.class, args);
        System.out.println(">>> Vrp-Application FIN DE COMPILATION >>>");
    }
}
