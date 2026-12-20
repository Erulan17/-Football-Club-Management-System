package com.footballclub.controller;

import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.RegistrationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end tests of the HTML pages through the full Spring stack
 * (security, controllers, services, JPA, Thymeleaf) with MockMvc.
 * Each test runs in a transaction that is rolled back afterwards.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WebControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private RegistrationRepository registrationRepository;

    // ---------------- customer flow ----------------

    @Test
    void publicPagesRenderWithDatabaseContent() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Real Madrid")))
                .andExpect(content().string(containsString("Most valuable players")));
        mvc.perform(get("/teams")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Manchester City")));
        mvc.perform(get("/teams/1")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Kylian Mbappé")));
        mvc.perform(get("/matches")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Champions League")));
        mvc.perform(get("/matches/1")).andExpect(status().isOk());
    }

    @Test
    void playerListSupportsSearchFilterAndSort() throws Exception {
        mvc.perform(get("/players").param("q", "haaland"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Erling Haaland")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Kylian Mbappé"))));
        mvc.perform(get("/players").param("position", "GOALKEEPER").param("sort", "valueDesc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thibaut Courtois")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Harry Kane"))));
    }

    @Test
    void playerDetailsShowPositionSpecificStatistics() throws Exception {
        mvc.perform(get("/players/11")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Erling Haaland")))
                .andExpect(content().string(containsString("Goals")))
                .andExpect(content().string(containsString("Performance score")));
        mvc.perform(get("/players/1")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Clean sheets")));
    }

    @Test
    void unknownPlayerShowsA404Page() throws Exception {
        mvc.perform(get("/players/9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Player with id 9999 was not found")));
    }

    @Test
    void invalidRegistrationShowsValidationMessages() throws Exception {
        long before = registrationRepository.count();
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "")
                        .param("age", "12")
                        .param("email", "not-an-email")
                        .param("phone", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration/form"))
                .andExpect(model().attributeHasFieldErrors("form", "fullName", "age", "email", "phone", "position"))
                .andExpect(content().string(containsString("Enter a valid email address")));
        assertThat(registrationRepository.count()).isEqualTo(before);
    }

    @Test
    void validRegistrationIsSavedAndConfirmed() throws Exception {
        long before = registrationRepository.count();
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Test Applicant")
                        .param("age", "20")
                        .param("position", "DEFENDER")
                        .param("email", "applicant@example.com")
                        .param("phone", "+996 555 123 456")
                        .param("message", "Hello"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register/success"))
                .andExpect(flash().attributeExists("submittedId"));
        assertThat(registrationRepository.count()).isEqualTo(before + 1);
    }

    // ---------------- security ----------------

    @Test
    void adminPagesRequireLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/admin/players")).andExpect(status().is3xxRedirection());
    }

    @Test
    void demoAdminAccountCanLogIn() throws Exception {
        mvc.perform(formLogin("/login").user("admin").password("admin123"))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/admin"));
        mvc.perform(formLogin("/login").user("admin").password("wrong"))
                .andExpect(unauthenticated());
    }

    // ---------------- admin flow ----------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPagesRender() throws Exception {
        for (String url : new String[]{"/admin", "/admin/players", "/admin/players/new", "/admin/players/3/edit",
                "/admin/teams", "/admin/teams/1", "/admin/teams/new", "/admin/teams/1/edit",
                "/admin/coaches", "/admin/coaches/new", "/admin/coaches/1/edit", "/admin/stadiums",
                "/admin/stadiums/1/edit", "/admin/matches", "/admin/matches/new", "/admin/matches/1/edit",
                "/admin/transfers", "/admin/registrations", "/admin/registrations/1"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateAPlayer() throws Exception {
        long before = playerRepository.count();
        mvc.perform(post("/admin/players").with(csrf())
                        .param("fullName", "Fresh Forward")
                        .param("age", "21")
                        .param("nationality", "Kyrgyzstan")
                        .param("position", "FORWARD")
                        .param("jerseyNumber", "77")
                        .param("marketValue", "1.50")
                        .param("teamId", "1")
                        .param("goals", "5")
                        .param("assists", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/players"))
                .andExpect(flash().attribute("success", "Fresh Forward was created"));
        assertThat(playerRepository.count()).isEqualTo(before + 1);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateJerseyIsReportedOnTheForm() throws Exception {
        mvc.perform(post("/admin/players").with(csrf())
                        .param("fullName", "Second Nine")
                        .param("age", "21")
                        .param("nationality", "Spain")
                        .param("position", "FORWARD")
                        .param("jerseyNumber", "9")   // Mbappé already wears 9 at Real Madrid
                        .param("marketValue", "1")
                        .param("teamId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/players/form"))
                .andExpect(content().string(containsString("Jersey number 9 is already taken at Real Madrid")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void transferWithInsufficientBudgetShowsAnError() throws Exception {
        // FC Barcelona has 60 M EUR; Haaland (id 11) plays for Manchester City (id 3)
        mvc.perform(post("/admin/transfers").with(csrf())
                        .param("playerId", "12")
                        .param("fromTeamId", "3")
                        .param("toTeamId", "2")
                        .param("fee", "150"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FC Barcelona cannot afford this transfer")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validTransferMovesThePlayer() throws Exception {
        mvc.perform(post("/admin/transfers").with(csrf())
                        .param("playerId", "11")
                        .param("fromTeamId", "3")
                        .param("toTeamId", "5")
                        .param("fee", "120"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", containsString("Transfer completed: Erling Haaland moved to Liverpool FC for 120 M EUR")));
        assertThat(playerRepository.findById(11L).orElseThrow().getTeam().getName()).isEqualTo("Liverpool FC");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void approvingARegistrationCreatesAPlayer() throws Exception {
        long before = playerRepository.count();
        mvc.perform(post("/admin/registrations/1/approve").with(csrf())
                        .param("jerseyNumber", "88")
                        .param("marketValue", "0.5")
                        .param("nationality", "Kyrgyzstan")
                        .param("teamId", "1"))
                .andExpect(status().is3xxRedirection());
        assertThat(playerRepository.count()).isEqualTo(before + 1);
        assertThat(registrationRepository.findById(1L).orElseThrow().getStatus().name()).isEqualTo("APPROVED");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void teamWithHistoryCannotBeDeleted() throws Exception {
        mvc.perform(post("/admin/teams/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", containsString("cannot be deleted")));
    }
}
