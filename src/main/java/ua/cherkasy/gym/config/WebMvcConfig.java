package ua.cherkasy.gym.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ua.cherkasy.gym.interceptor.AuthenticationInterceptor;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "ua.cherkasy.gym")
public class WebMvcConfig implements WebMvcConfigurer {
    private final AuthenticationInterceptor authenticationInterceptor;

    public WebMvcConfig(AuthenticationInterceptor authenticationInterceptor) {
        this.authenticationInterceptor = authenticationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/v1/auth/register/trainee",
                        "/api/v1/auth/register/trainer",
                        "/api/v1/auth/login",
                        "/api/v1/trainings",
                        "/swagger-ui/**",
                        "/v2/api-docs"
                );
    }
}
