package com.greysistore.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.greysistore.catalogo.FotosService;

/** Sirve las fotos subidas desde el panel en /subidas/**. */
@Configuration
public class SubidasConfig implements WebMvcConfigurer {

    private final FotosService fotos;

    public SubidasConfig(FotosService fotos) {
        this.fotos = fotos;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/subidas/**")
                .addResourceLocations(fotos.getCarpeta().toUri().toString() + "/")
                .setCachePeriod(60 * 60 * 24 * 30);
    }
}
