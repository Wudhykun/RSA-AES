package com.practice.rsa.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.nio.file.Path

@Configuration
class WebConfig : WebMvcConfigurer {
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        val uploadPath = Path.of("uploads").toAbsolutePath().toUri().toString()

        registry.addResourceHandler("/rsa/files/**")
            .addResourceLocations(uploadPath)
    }
}