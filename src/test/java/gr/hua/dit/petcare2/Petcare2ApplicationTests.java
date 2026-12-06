package gr.hua.dit.petcare2;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class Petcare2ApplicationTests {

    private static final String TEST_JWT_SECRET = generateSecret();

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JwtDecoder jwtDecoder;

    private static String generateSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:petcare-test;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE"
        );

        registry.add("spring.datasource.username", () -> "sa");

        registry.add("spring.datasource.password", () -> "");

        registry.add("security.jwt.secret", () -> TEST_JWT_SECRET);
    }

    @Test
    void contextLoads() {
    }

    @Test
    void jwtEncodingAndDecodingWorks() {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("petcare-test")
                .subject("test-user")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        Jwt decodedToken = jwtDecoder.decode(token);

        assertEquals("test-user", decodedToken.getSubject());
    }
}