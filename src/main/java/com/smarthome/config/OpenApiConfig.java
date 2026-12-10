package com.smarthome.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// описание API для Swagger UI: http://localhost:8080/swagger-ui.html
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Умный дом API")
                        .version("1.0")
                        .description("""
                                Система управления устройствами умного дома.

                                Как пользоваться: выполните POST /api/auth/login (например admin / admin123),
                                сервер поставит HttpOnly cookie с токеном, после этого все запросы ниже работают
                                прямо отсюда. Токен в браузере не виден из JavaScript, так и задумано."""))
                .components(new Components().addSecuritySchemes("cookieAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("access_token")))
                .addSecurityItem(new SecurityRequirement().addList("cookieAuth"));
    }
}
