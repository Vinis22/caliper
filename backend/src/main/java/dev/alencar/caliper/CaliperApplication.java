package dev.alencar.caliper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class CaliperApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(CaliperApplication.class, args);
    }
}
