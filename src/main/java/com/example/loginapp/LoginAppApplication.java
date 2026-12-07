package com.example.loginapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class LoginAppApplication extends SpringBootServletInitializer {

    /** Entry point used by an external servlet container (e.g. Tomcat) when the WAR is deployed. */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(LoginAppApplication.class);
    }

    /** Entry point used by `mvn spring-boot:run` or `java -jar login-app.war`. */
    public static void main(String[] args) {
        SpringApplication.run(LoginAppApplication.class, args);
    }
}
