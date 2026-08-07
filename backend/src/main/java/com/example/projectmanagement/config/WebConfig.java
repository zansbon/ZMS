package com.example.projectmanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        for (HttpMessageConverter<?> converter : converters) {
            if (converter.getClass().getName().contains("StringHttpMessageConverter")) {
                try {
                    java.lang.reflect.Method setDefaultCharset = converter.getClass().getMethod("setDefaultCharset", java.nio.charset.Charset.class);
                    setDefaultCharset.invoke(converter, StandardCharsets.UTF_8);
                } catch (Exception e) {
                    // ignore
                }
            }
        }
    }
}
