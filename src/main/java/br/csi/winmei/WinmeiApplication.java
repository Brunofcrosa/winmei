package br.csi.winmei;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "Winmei - API de Portfólio",
                version = "1.0",
                description = "API REST para gerenciar projetos, funcionários e notícias da Winmei",
                contact = @Contact(name = "Winmei")
        )
)
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SpringBootApplication
public class WinmeiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WinmeiApplication.class, args);
    }
}
