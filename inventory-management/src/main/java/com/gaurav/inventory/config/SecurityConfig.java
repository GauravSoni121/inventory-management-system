package com.gaurav.inventory.config;

import com.gaurav.inventory.security.JwtAuthenticationFilter;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        // Authentication
                        .requestMatchers(
                                "/api/auth/register-admin",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers("/api/auth/users")
                        .hasRole("ADMIN")

                        // Product APIs
                        .requestMatchers(HttpMethod.GET,
                                "/api/products",
                                "/api/products/**")
                        .hasAnyRole("ADMIN", "MANAGER", "STAFF")

                        .requestMatchers(HttpMethod.POST, "/api/products/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/api/products/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/products/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/products/**")
                        .hasRole("ADMIN")

                        // Inventory APIs
                        .requestMatchers(HttpMethod.GET, "/api/inventory/**")
                        .hasAnyRole("ADMIN", "MANAGER", "STAFF")

                        .requestMatchers(HttpMethod.POST,
                                "/api/inventory/receive",
                                "/api/inventory/transfer")
                        .hasAnyRole("ADMIN", "MANAGER")

                        .requestMatchers(HttpMethod.POST, "/api/inventory/issue")
                        .hasAnyRole("ADMIN", "MANAGER", "STAFF")

                        // Purchase Order APIs
                        .requestMatchers(HttpMethod.GET, "/api/purchase-orders/**")
                        .hasAnyRole("ADMIN", "MANAGER", "STAFF")

                        .requestMatchers(HttpMethod.POST,
                                "/api/purchase-orders",
                                "/api/purchase-orders/*/receive")
                        .hasAnyRole("ADMIN", "MANAGER")

                        // Sales Order APIs
                        .requestMatchers(HttpMethod.GET, "/api/sales-orders/**")
                        .hasAnyRole("ADMIN", "MANAGER", "STAFF")

                        .requestMatchers(HttpMethod.POST,
                                "/api/sales-orders",
                                "/api/sales-orders/*/fulfill")
                        .hasAnyRole("ADMIN", "MANAGER", "STAFF")

                        // All other endpoints denied
                        .anyRequest().denyAll()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}