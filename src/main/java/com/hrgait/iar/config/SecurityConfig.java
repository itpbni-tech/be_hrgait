package com.hrgait.iar.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // 1. Batasi Portal Login hanya untuk POST dan OPTIONS
                        .requestMatchers(HttpMethod.OPTIONS, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()

                        // Izinkan preflight OPTIONS untuk endpoint API lainnya
                        .requestMatchers(HttpMethod.OPTIONS, "/api/v1/**").permitAll()

                        // Portal Register Internal (Wajib Token Admin)
                        .requestMatchers("/api/v1/auth/register").hasAuthority("ROLE_ADMIN")

                        // App
                        .requestMatchers("/api/v1/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET,"/api/v1/rooms/**").permitAll()
                        .requestMatchers("/api/v1/rooms/**").authenticated()

                        // Bookings: GET publik tanpa login, method lainnya wajib token
                        .requestMatchers(HttpMethod.GET, "/api/v1/bookings/**").permitAll()
                        .requestMatchers("/api/v1/bookings/**").authenticated()

                        // End point harus sudah didaftarkan
                        .anyRequest().denyAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> allowedOrigins = List.of(
                "http://localhost:3000",
                "http://localhost:800",
                "http://10.101.56.212:800",
                "http://202.51.103.154:3001"
        );

        // Konfigurasi ketat khusus /api/v1/auth/login
        CorsConfiguration loginCors = new CorsConfiguration();
        loginCors.setAllowedOrigins(allowedOrigins);
        loginCors.setAllowedMethods(List.of("POST", "OPTIONS"));
        loginCors.setAllowedHeaders(List.of("Content-Type", "Accept"));
        loginCors.setMaxAge(86400L);

        // Konfigurasi standar untuk endpoint lainnya
        CorsConfiguration apiCors = new CorsConfiguration();
        apiCors.setAllowedOrigins(allowedOrigins);
        apiCors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        apiCors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        apiCors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/v1/auth/login", loginCors);
        source.registerCorsConfiguration("/api/v1/**", apiCors);
        return source;
    }
}
