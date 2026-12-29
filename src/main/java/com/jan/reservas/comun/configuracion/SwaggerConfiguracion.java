package com.jan.reservas.comun.configuracion;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguracion
{
    @Bean
    public OpenAPI documentacionApi()
    {
        return new OpenAPI().info(new Info().title("Reservas de pistas").description("API para gestionar las reservas de las pistas de un club deportivo").version("1.0.0"));
    }
}
