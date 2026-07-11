package com.order.product.UserOrder.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userOrderOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User Order API")
                        .description("""
                                REST API for managing user orders.

                                Use this documentation to create orders, fetch orders by date range,
                                fetch paginated orders, and fetch all orders for a specific user.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("User Order Team")
                                .email("support@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8200")
                                .description("Local development server")))
                .tags(List.of(
                        new Tag()
                                .name("Orders")
                                .description("Create and query order records")))
                .externalDocs(new ExternalDocumentation()
                        .description("Springdoc OpenAPI documentation")
                        .url("https://springdoc.org/"));
    }

    @Bean
    public GroupedOpenApi ordersApi() {
        return GroupedOpenApi.builder()
                .group("orders")
                .pathsToMatch("/api/orders/**", "/api/orders")
                .build();
    }
}
