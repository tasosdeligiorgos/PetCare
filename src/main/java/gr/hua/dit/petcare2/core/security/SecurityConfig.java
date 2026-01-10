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
        gac.setAuthorityPrefix("");              // επειδή στο token γράφεις ήδη ROLE_OWNER / ROLE_VET
        gac.setAuthoritiesClaimName("scope");    // claim που βάζεις στο JWT

        JwtAuthenticationConverter jac = new JwtAuthenticationConverter();
        jac.setJwtGrantedAuthoritiesConverter(gac);

        http.securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()

                        // Pets
                        .requestMatchers(HttpMethod.GET, "/api/pets/**", "/api/owners/*/pets").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.POST, "/api/owners/*/pets").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/pets/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/pets/**").hasRole("OWNER")

                        // Visits
                        .requestMatchers(HttpMethod.GET, "/api/pets/*/visits", "/api/owners/*/visits").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.POST, "/api/pets/*/visits").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH, "/api/visits/*/status").hasRole("VET")

                        // Notes
                        .requestMatchers(HttpMethod.GET, "/api/pets/*/notes").hasAnyRole("OWNER", "VET")
                        .requestMatchers(HttpMethod.POST, "/api/pets/*/notes").hasRole("VET")

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jac))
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

                        // OWNER UI
                        .requestMatchers("/ui/owner/**").hasRole("OWNER")
                        .requestMatchers("/ui/owners/**").hasRole("OWNER")

                        // VET UI
                        .requestMatchers("/ui/vet/**").hasRole("VET")
                        .requestMatchers("/ui/vets/**").hasRole("VET")

                        // pets routes που θέλουμε να βλέπουν OWNER + VET (π.χ. notes)
                        .requestMatchers("/ui/pets/*/notes/**").hasAnyRole("OWNER", "VET")

                        // visits booking page μόνο OWNER
                        .requestMatchers("/ui/pets/*/visits/**").hasRole("OWNER")

                        // ό,τι άλλο UI έχεις
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/ui", true)  // HomeController κάνει redirect ανά ρόλο
                        .permitAll()
                )
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"));

        // H2 console frames + CSRF exception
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
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${security.jwt.secret}") String secret) {
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    @Bean
    public JwtEncoder jwtEncoder(@Value("${security.jwt.secret}") String secret) {
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }
}
