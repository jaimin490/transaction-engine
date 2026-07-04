package com.txnengine.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI transactionCategorisationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Transaction Ingestion & Rule-Based Categorisation Engine API")
                        .description("REST APIs for managing transactions, rule-based matching, and spending analytics.")
                        .version("1.0"));
    }
}
