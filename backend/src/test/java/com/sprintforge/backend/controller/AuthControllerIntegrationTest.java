package com.sprintforge.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'integration bout-en-bout du flux d'authentification (inscription puis
 * connexion), sur une base H2 en memoire. Utilise un bloc de texte Java (Java 15+)
 * pour le corps JSON de la requete : plus lisible qu'une concatenation de chaines.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void inscriptionPuisConnexion_renvoieUnJetonJwtValide() throws Exception {
        String registerBody = """
                {
                    "username": "nouveau_dev",
                    "email": "nouveau.dev@sprintforge.dev",
                    "password": "MotDePasse1!"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.username").value("nouveau_dev"))
                .andExpect(jsonPath("$.data.role").value("DEVELOPER"))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());

        String loginBody = """
                {
                    "username": "nouveau_dev",
                    "password": "MotDePasse1!"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    @Test
    void inscription_refuseUnMotDePasseTropFaible() throws Exception {
        String weakPasswordBody = """
                {
                    "username": "utilisateur_faible",
                    "email": "faible@sprintforge.dev",
                    "password": "azerty"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weakPasswordBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void connexion_refuseeAvecDeMauvaisIdentifiants() throws Exception {
        String badLoginBody = """
                {
                    "username": "utilisateur_inexistant",
                    "password": "peuImporte1!"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLoginBody))
                .andExpect(status().isUnauthorized());
    }
}
