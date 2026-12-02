package com.dgangas.matchodds;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.IOException;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MatchOddsApiIntegrationTest {

    private static final EmbeddedPostgres POSTGRES = startPostgres();

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "postgres");
    }

    @AfterAll
    static void stopPostgres() throws IOException {
        POSTGRES.close();
    }

    @Test
    void fullCrudFlowForMatchAndOdds() throws Exception {
        // create a match together with one odd
        MvcResult created = mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"match_date":"2021-03-31","match_time":"12:00","team_a":"OSFP",
                                 "team_b":"PAO","sport":1,"odds":[{"specifier":"X","odd":1.5}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("OSFP-PAO"))
                .andExpect(jsonPath("$.odds", hasSize(1)))
                .andReturn();
        String matchUrl = created.getResponse().getHeader("Location");

        // add a second odd, then try to add the same specifier again
        mockMvc.perform(post(matchUrl + "/odds").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"specifier\":\"1\",\"odd\":10.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.specifier").value("1"));
        mockMvc.perform(post(matchUrl + "/odds").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"specifier\":\"1\",\"odd\":2.20}"))
                .andExpect(status().isConflict());

        // read it back with its odds
        MvcResult read = mockMvc.perform(get(matchUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sport").value("FOOTBALL"))
                .andExpect(jsonPath("$.odds", hasSize(2)))
                .andExpect(content().string(containsString("\"odd\":1.5}")))
                .andExpect(content().string(containsString("\"odd\":10}")))
                .andReturn();
        String body = read.getResponse().getContentAsString();
        long oddsId = Long.parseLong(body.replaceAll("(?s).*\"odds\":\\[\\{\"id\":(\\d+).*", "$1"));

        // update the match and one odd
        mockMvc.perform(put(matchUrl).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Derby","match_date":"2021-04-01","match_time":"20:30",
                                 "team_a":"OSFP","team_b":"PAO","sport":"FOOTBALL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Derby"))
                .andExpect(jsonPath("$.match_time").value("20:30"));
        mockMvc.perform(put(matchUrl + "/odds/" + oddsId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"specifier\":\"X\",\"odd\":1.65}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.odd").value(1.65));

        // list with filters
        mockMvc.perform(get("/api/matches").param("sport", "football").param("team", "osfp"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.content[0].odds").doesNotExist());
        mockMvc.perform(get("/api/matches").param("sport", "BASKETBALL"))
                .andExpect(jsonPath("$.total_elements").value(0));

        // delete one odd, then the match (cascades to the remaining odd)
        mockMvc.perform(delete(matchUrl + "/odds/" + oddsId)).andExpect(status().isNoContent());
        mockMvc.perform(get(matchUrl + "/odds")).andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(delete(matchUrl)).andExpect(status().isNoContent());
        mockMvc.perform(get(matchUrl)).andExpect(status().isNotFound());
        mockMvc.perform(get(matchUrl + "/odds")).andExpect(status().isNotFound());
    }

    @Test
    void oddsOfAnotherMatchAreNotReachable() throws Exception {
        String first = createMatch("AEK", "PAOK");
        String second = createMatch("ARIS", "OFI");
        MvcResult odd = mockMvc.perform(post(first + "/odds").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"specifier\":\"2\",\"odd\":3.40}"))
                .andExpect(status().isCreated())
                .andReturn();
        String oddsId = odd.getResponse().getHeader("Location").replaceAll(".*/", "");

        mockMvc.perform(get(second + "/odds/" + oddsId)).andExpect(status().isNotFound());
    }

    @Test
    void openApiSpecIsPublished() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/matches/{matchId}/odds/{oddsId}']").exists());
    }

    @Test
    void demoUiIsServedAsStaticPage() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/matches")));
    }

    @Test
    void notFoundProblemContainsTheRequestPath() throws Exception {
        mockMvc.perform(get("/api/matches/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.instance").value("/api/matches/999999"));
    }

    @Test
    void invalidSortPropertyReturns400() throws Exception {
        mockMvc.perform(get("/api/matches").param("sort", "doesNotExist"))
                .andExpect(status().isBadRequest());
    }

    private String createMatch(String teamA, String teamB) throws Exception {
        return mockMvc.perform(post("/api/matches").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"match_date":"2021-05-01","match_time":"18:00","team_a":"%s",
                                 "team_b":"%s","sport":"FOOTBALL"}
                                """.formatted(teamA, teamB)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private static EmbeddedPostgres startPostgres() {
        try {
            return EmbeddedPostgres.start();
        } catch (IOException e) {
            throw new IllegalStateException("Could not start embedded PostgreSQL", e);
        }
    }
}
