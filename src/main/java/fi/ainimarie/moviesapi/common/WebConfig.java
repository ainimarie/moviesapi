package fi.ainimarie.moviesapi.common;

import fi.ainimarie.moviesapi.MoviesapiApplication;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Adds the {@code /api} prefix to every controller in this application.
 * Controllers from libraries (such as springdoc) are not affected.
 */
@Configuration
class WebConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(@NonNull PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", HandlerTypePredicate.forBasePackageClass(MoviesapiApplication.class));
    }
}
