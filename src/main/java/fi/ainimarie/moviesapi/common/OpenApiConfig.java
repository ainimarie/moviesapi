package fi.ainimarie.moviesapi.common;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Movies API", version = "v1",
        description = "List, search and add movies. Seeded from movies-compact.json."))
class OpenApiConfig {
}
