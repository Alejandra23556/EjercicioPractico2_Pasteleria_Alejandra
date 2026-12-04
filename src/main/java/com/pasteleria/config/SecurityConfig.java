package com.pasteleria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/login",
                    "/registro/**",
                    "/postres/catalogo",
                    "/consultas/postres",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/images/**",
                    "/webjars/**",
                    "/acceso-denegado",
                    "/error"
                ).permitAll()

                .requestMatchers(
                    "/carrito/**",
                    "/pedidos/mis-pedidos",
                    "/pedidos/mis-pedidos/**"
                ).hasRole("CLIENTE")

                .requestMatchers(
                    "/postres/**",
                    "/categorias/**",
                    "/usuarios/**",
                    "/parametros/**",
                    "/consultas/reporte/**",
                    "/reportes/**"
                ).hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso-denegado")
            );

        return http.build();
    }
}