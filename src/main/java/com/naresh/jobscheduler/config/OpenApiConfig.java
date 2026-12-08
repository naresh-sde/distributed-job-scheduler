package com.naresh.jobscheduler.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI schedulerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Distributed Job Scheduler API")
                .version("v1")
                .description("Schedule, trigger and track jobs across distributed nodes")
                .contact(new Contact().name("Naresh Nagula")));
    }
}
