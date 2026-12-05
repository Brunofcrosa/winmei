package br.csi.winmei.infra;

import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.List;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;

@Configuration
public class OpenApiConfig {
    @Bean
    OperationCustomizer consultasComTokenOpcional() {
        return (operacao, metodo) -> {
            if (metodo.hasMethodAnnotation(GetMapping.class)) {
                operacao.setSecurity(List.of(
                        new SecurityRequirement().addList("bearerAuth"),
                        new SecurityRequirement()));
            }
            if (metodo.hasMethodAnnotation(io.swagger.v3.oas.annotations.security.SecurityRequirement.class)) {
                operacao.getResponses().putIfAbsent("401", new ApiResponse().description("Token ausente ou inv�lido"));
                operacao.getResponses().putIfAbsent("403", new ApiResponse().description("Sem permiss�o"));
            }
            return operacao;
        };
    }
}
