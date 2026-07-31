package com.sprintforge.backend.security;

import com.sprintforge.backend.domain.entity.User;
import com.sprintforge.backend.domain.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "dGVzdFNlY3JldEtleUZvclVuaXRUZXN0c09ubHlNdXN0QmVMb25nRW5vdWdoRm9ySFMyNTZBbGdvcml0aG0=";

    private JwtService jwtService;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 3_600_000L);

        sampleUser = User.builder()
                .username("dev1")
                .email("dev1@sprintforge.dev")
                .password("ignore")
                .role(Role.DEVELOPER)
                .enabled(true)
                .build();
    }

    @Test
    void genereUnTokenDontOnPeutExtraireLeNomUtilisateur() {
        String token = jwtService.generateToken(sampleUser);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("dev1");
    }

    @Test
    void unTokenFraichementGenere_estValidePourSonUtilisateur() {
        String token = jwtService.generateToken(sampleUser);

        assertThat(jwtService.isTokenValid(token, sampleUser)).isTrue();
    }

    @Test
    void unToken_nEstPasValidePourUnAutreUtilisateur() {
        String token = jwtService.generateToken(sampleUser);

        User autreUtilisateur = User.builder()
                .username("dev2")
                .email("dev2@sprintforge.dev")
                .password("ignore")
                .role(Role.DEVELOPER)
                .build();

        assertThat(jwtService.isTokenValid(token, autreUtilisateur)).isFalse();
    }

    @Test
    void unTokenExpire_nEstPlusValide() {
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", -1000L); // deja expire
        String token = jwtService.generateToken(sampleUser);

        assertThat(jwtService.isTokenValid(token, sampleUser)).isFalse();
    }
}
