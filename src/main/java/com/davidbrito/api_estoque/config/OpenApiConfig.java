package com.davidbrito.api_estoque.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_SEGURANCA = "bearer-jwt";

    @Bean
    public OpenAPI apiEstoqueOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                        .title("API de Estoque e Vendas")
                        .description("API REST para controle de estoque, categorias e vendas, " +
                                "com autenticação JWT e perfis de acesso (ADMIN e VENDEDOR).")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_SEGURANCA, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_SEGURANCA));
    }
}
