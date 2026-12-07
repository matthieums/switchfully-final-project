package com.lms.lms.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ProvisioningInterceptor provisioning;

    public WebConfig(ProvisioningInterceptor provisioning) {
        this.provisioning = provisioning;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(provisioning);
    }
}
