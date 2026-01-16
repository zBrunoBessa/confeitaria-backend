package com.brunobessa.confeitaria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
public class CorsConfig {

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();

    // Permitir origens específicas (em produção, seja mais restritivo)
    configuration.setAllowedOriginPatterns(Arrays.asList("*"));

    // Permitir métodos HTTP
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

    // Permitir headers
    configuration.setAllowedHeaders(Arrays.asList("*"));

    // Permitir credentials
    configuration.setAllowCredentials(true);

    // Expor headers necessários
    configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

    // Aplicar configuração para todas as rotas
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);

    return source;
  }
}

