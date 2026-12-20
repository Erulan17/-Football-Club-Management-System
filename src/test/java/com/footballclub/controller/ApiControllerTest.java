package com.footballclub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** REST API: JSON bodies, HTTP status codes, error responses and security. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiControllerTest {

    private static final String NEW_PLAYER = """
            {"fullName":"Api Player","age":22,"nationality":"Kyrgyzstan","position":"DEFENDER",
             "jerseyNumber":66,"marketValue":2.5,"teamId":2,"tackles":10,"interceptions":4}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void listAndGetPlayers() throws Exception {
        mvc.perform(get("/api/players"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(20))));
        mvc.perform(get("/api/players/11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Erling Haaland"))
                .andExpect(jsonPath("$.position").value("FORWARD"))
                .andExpect(jsonPath("$.statistics.Goals").value(34));
        mvc.perform(get("/api/players").param("position", "GOALKEEPER"))
                .andExpect(jsonPath("$[*].position", everyItem(is("GOALKEEPER"))));
    }

    @Test
    void missingPlayerReturns404Json() throws Exception {
        mvc.perform(get("/api/players/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Player with id 9999 was not found"));
    }

    @Test
    void writingRequiresAdmin() throws Exception {
        mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(NEW_PLAYER))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/registrations")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanCreateUpdateAndDeleteAPlayer() throws Exception {
        String location = mvc.perform(post("/api/players").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_PLAYER))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.teamName").value("FC Barcelona"))
                .andExpect(jsonPath("$.performanceScore").value(32.0))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PLAYER.replace("\"age\":22", "\"age\":23")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(23));

        mvc.perform(delete(location).with(httpBasic("admin", "admin123")))
                .andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/players").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"age\":10,\"position\":\"FORWARD\",\"jerseyNumber\":120}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.age").value("Age must be at least 15"))
                .andExpect(jsonPath("$.fieldErrors.jerseyNumber").exists());
    }

    @Test
    void transferApiReportsInsufficientBudgetAs422() throws Exception {
        mvc.perform(post("/api/transfers").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":12,\"toTeamId\":2,\"fee\":150}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message", containsString("cannot afford")));
    }

    @Test
    void otherEndpointsWork() throws Exception {
        mvc.perform(get("/api/teams")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)));
        mvc.perform(get("/api/teams/1/players")).andExpect(status().isOk());
        mvc.perform(get("/api/matches").param("scope", "upcoming")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].status", everyItem(anyOf(is("SCHEDULED"), is("POSTPONED"), is("LIVE")))));
        mvc.perform(get("/api/transfers")).andExpect(status().isOk());
        mvc.perform(get("/api/statistics/standings")).andExpect(status().isOk());
        mvc.perform(get("/api/registrations").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
    }
}
