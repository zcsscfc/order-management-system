package com.example.ordermanagement.config;

import com.example.ordermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private UserService userService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 首先配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 允许所有人访问静态资源和公共页面
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/")).permitAll()
                        .requestMatchers(AntPathRequestMatcher.antMatcher( "/login")).permitAll()
                        .requestMatchers(AntPathRequestMatcher.antMatcher( "/css/**")).permitAll()
                        // 角色管理只有管理员可以访问（包括所有HTTP方法）
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/roles/**")).hasRole("ADMIN")
                        // 用户管理只有管理员可以访问（包括所有HTTP方法）
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/users/**")).hasRole("ADMIN")
                        // 订单管理需要ADMIN或SALES角色（包括所有HTTP方法）
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/orders/**")).hasAnyRole("ADMIN", "SALES")
                        .requestMatchers(new MvcRequestMatcher(new HandlerMappingIntrospector(),"/h2-console/**")).permitAll()
                        // 其他所有请求需要认证
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                // CSRF保护
                .csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
                        // CSRF保护默认启用
                )
                // 允许在iframe中显示（用于Thymeleaf页面）
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions
                                .sameOrigin()
                        )
                );

        return http.build();
    }
}

