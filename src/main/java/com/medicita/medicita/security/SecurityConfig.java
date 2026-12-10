package com.medicita.medicita.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/", "/*.html", "/css/**", "/js/**",
                                 "/img/**", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/", "/login", "/registro", "/dashboard", "/dashboard_paciente",
                                 "/citas", "/citas_paciente", "/agendar_cita", "/buscar_especialista",
                                 "/historia_clinica_paciente", "/perfil_paciente", "/configuracion_paciente",
                                 "/dashboard_medico", "/citas_medico", "/pacientes_medico", "/historias_clinicas_medico",
                                 "/perfil_medico", "/usuarios", "/pacientes", "/especialistas", "/especialidades",
                                 "/historia_clinica", "/configuracion", "/reportes", "/reportes/pdf",
                                 "/prueba", "/prueba_paciente", "/imagenes/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/admin/medicos").hasAnyRole("ADMIN", "PACIENTE")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/medico/**").hasRole("MEDICO")
                .requestMatchers("/api/paciente/**").hasRole("PACIENTE")
                .anyRequest().authenticated()
            )
            .exceptionHandling(e -> e.authenticationEntryPoint(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}