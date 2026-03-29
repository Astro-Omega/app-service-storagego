package com.parallex.storagego.config;

import com.parallex.storagego.security.CustomUserDetailsService;
import com.parallex.storagego.security.JwtAuthenticationFilter;
import com.parallex.storagego.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración de seguridad para Spring Security con JWT
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;

    // CORS Configuration properties
    @Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:5173,http://localhost:8000}")
    private String allowedOrigins;

    @Value("${app.cors.allowed-methods:GET,POST,PUT,DELETE,PATCH,OPTIONS}")
    private String allowedMethods;

    @Value("${app.cors.allowed-headers:*}")
    private String allowedHeaders;

    @Value("${app.cors.exposed-headers:Authorization,Content-Type}")
    private String exposedHeaders;

    @Value("${app.cors.max-age:3600}")
    private long maxAge;

    @Value("${app.cors.allow-credentials:false}")
    private boolean allowCredentials;

    public SecurityConfig(CustomUserDetailsService userDetailsService, JwtTokenProvider jwtTokenProvider) {
        this.userDetailsService = userDetailsService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Configurar userDetailsService y passwordEncoder
                .userDetailsService(userDetailsService)
                // ...existing code...
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authz -> authz
                        // Endpoints públicos
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Endpoints de productos (públicos para lectura)
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()

                        // Endpoints protegidos
                        .requestMatchers(HttpMethod.POST, "/api/productos/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasAnyRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasAnyRole("ADMIN")

                        // Movimientos e inventario
                        .requestMatchers(HttpMethod.GET, "/api/movimientos/**").hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.POST, "/api/movimientos/**").hasAnyRole("ADMIN", "USER")

                        // Notificaciones
                        .requestMatchers("/api/notificaciones/**").hasAnyRole("ADMIN", "USER")

                        // Reportes
                        .requestMatchers("/api/reportes/**").hasAnyRole("ADMIN")

                        // Usuarios (gestión)
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // Cualquier otra solicitud debe estar autenticada
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Leer orígenes desde properties y convertir a lista
        List<String> origins = Arrays.asList(allowedOrigins.split(","));
        configuration.setAllowedOrigins(origins);
        
        // Leer métodos desde properties
        List<String> methods = Arrays.asList(allowedMethods.split(","));
        configuration.setAllowedMethods(methods);
        
        // Leer headers desde properties
        if (allowedHeaders.equals("*")) {
            configuration.setAllowedHeaders(Arrays.asList("*"));
        } else {
            List<String> headers = Arrays.asList(allowedHeaders.split(","));
            configuration.setAllowedHeaders(headers);
        }
        
        // Leer headers expuestos desde properties
        List<String> exposed = Arrays.asList(exposedHeaders.split(","));
        configuration.setExposedHeaders(exposed);
        
        // Configurar credenciales y max-age
        configuration.setAllowCredentials(allowCredentials);
        configuration.setMaxAge(maxAge);
        
        // Log de configuración (para debugging)
        System.out.println("=== CORS Configuration Loaded ===");
        System.out.println("Allowed Origins: " + origins);
        System.out.println("Allowed Methods: " + methods);
        System.out.println("Allowed Headers: " + (allowedHeaders.equals("*") ? "*" : Arrays.asList(allowedHeaders.split(","))));
        System.out.println("Exposed Headers: " + exposed);
        System.out.println("Allow Credentials: " + allowCredentials);
        System.out.println("Max Age: " + maxAge + " seconds");
        System.out.println("================================");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

