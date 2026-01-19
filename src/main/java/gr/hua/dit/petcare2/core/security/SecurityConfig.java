package gr.hua.dit.petcare2.core.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    // ================= API (JWT, Stateless) =================
    @Bean
    @Order(1)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {

        JwtGrantedAuthoritiesConverter gac = new JwtGrantedAuthoritiesConverter();
        gac.setAuthorityPrefix("");              // ROLE_OWNER / ROLE_VET
        gac.setAuthoritiesClaimName("scope");    // claim στο JWT

        JwtAuthenticationConverter jac = new JwtAuthenticationConverter();
        jac.setJwtGrantedAuthoritiesConverter(gac);

        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/auth/**").permitAll()

                        // Persons (λίστες vets/owners)
                        .requestMatchers(HttpMethod.GET, "/api/persons/**").hasAnyRole("OWNER", "VET")

                        // ================= PETS =================
                        // GET/POST /api/pets/owners/{ownerId}
                        .requestMatchers(HttpMethod.GET,  "/api/pets/owners/*").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.POST, "/api/pets/owners/*").hasRole("OWNER")

                        // GET/PUT/DELETE /api/pets/{petId}
                        .requestMatchers(HttpMethod.GET,    "/api/pets/*").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.PUT,    "/api/pets/*").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/pets/*").hasRole("OWNER")

                        // ================= VISITS =================
                        .requestMatchers(HttpMethod.GET,  "/api/pets/*/visits", "/api/owners/*/visits").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.POST, "/api/pets/*/visits").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH,"/api/visits/*/status").hasRole("VET")

                        // ================= NOTES =================
                        .requestMatchers(HttpMethod.GET,  "/api/pets/*/notes").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.POST, "/api/pets/*/notes").hasRole("VET")

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth ->
                        oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jac))
                );

        return http.build();
    }

    // ================= UI (Session, Cookie) =================
    @Bean
    @Order(2)
    public SecurityFilterChain uiChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/v3/api-docs","/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html","/swagger-ui/index.html").permitAll()

                        // OWNER UI
                        .requestMatchers("/ui/owner/**").hasRole("OWNER")
                        .requestMatchers("/ui/owners/**").hasRole("OWNER")

                        // VET UI
                        .requestMatchers("/ui/vet/**").hasRole("VET")
                        .requestMatchers("/ui/vets/**").hasRole("VET")

                        // External Service (μόνο VET)
                        .requestMatchers("/ui/external/**").hasRole("VET")

                        // Notes: OWNER + VET
                        .requestMatchers("/ui/pets/*/notes/**").hasAnyRole("OWNER", "VET")

                        // Visits booking: μόνο OWNER
                        .requestMatchers("/ui/pets/*/visits/**").hasRole("OWNER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/ui", true)
                        .permitAll()
                )

                .sessionManagement(sm -> sm
                        .invalidSessionUrl("/login?expired")
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                );

        // H2 console
        http.headers(h -> h.frameOptions(f -> f.sameOrigin()));
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));

        return http.build();
    }


    // ================= Beans =================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${security.jwt.secret}") String secret) {
        var key = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    @Bean
    public JwtEncoder jwtEncoder(
            @Value("${security.jwt.secret}") String secret) {
        var key = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }
}

