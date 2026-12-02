package com.dgangas.matchodds.web;

import com.dgangas.matchodds.domain.Sport;
import com.dgangas.matchodds.exception.ResourceNotFoundException;
import com.dgangas.matchodds.service.MatchService;
import com.dgangas.matchodds.web.dto.MatchRequest;
import com.dgangas.matchodds.web.dto.MatchResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MatchController.class)
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MatchService matchService;

    @Test
    void createReturns201WithLocationAndSnakeCaseBody() throws Exception {
        when(matchService.create(any(MatchRequest.class))).thenReturn(new MatchResponse(1L, "OSFP-PAO",
                LocalDate.of(2021, 3, 31), LocalTime.NOON, "OSFP", "PAO", Sport.FOOTBALL, List.of()));

        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"match_date":"2021-03-31","match_time":"12:00",
                                 "team_a":"OSFP","team_b":"PAO","sport":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/matches/1"))
                .andExpect(jsonPath("$.team_a").value("OSFP"))
                .andExpect(jsonPath("$.match_time").value("12:00"))
                .andExpect(jsonPath("$.sport").value("FOOTBALL"));
    }

    @Test
    void sportCodeOneMeansFootballNotTheOrdinal() throws Exception {
        when(matchService.create(any(MatchRequest.class))).thenAnswer(invocation -> {
            MatchRequest request = invocation.getArgument(0);
            return new MatchResponse(1L, "x", request.matchDate(), request.matchTime(),
                    request.teamA(), request.teamB(), request.sport(), null);
        });

        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"match_date":"2021-03-31","match_time":"12:00",
                                 "team_a":"OSFP","team_b":"PAO","sport":1}
                                """))
                .andExpect(jsonPath("$.sport").value("FOOTBALL"));
    }

    @Test
    void invalidBodyReturns400ProblemWithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"match_time":"12:00","team_a":"PAO","team_b":"pao","sport":"FOOTBALL"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.matchDate").exists())
                .andExpect(jsonPath("$.errors.distinctTeams").value("team_a and team_b must be different"));

        verifyNoInteractions(matchService);
    }

    @Test
    void unknownSportReturns400() throws Exception {
        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"match_date":"2021-03-31","match_time":"12:00",
                                 "team_a":"OSFP","team_b":"PAO","sport":"TENNIS"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingMatchReturns404Problem() throws Exception {
        when(matchService.findById(99L)).thenThrow(ResourceNotFoundException.match(99L));

        mockMvc.perform(get("/api/matches/99"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.detail").value("Match 99 not found"));
    }

    @Test
    void listAcceptsLowercaseSportFilter() throws Exception {
        mockMvc.perform(get("/api/matches").param("sport", "basketball"))
                .andExpect(status().isOk());

        verify(matchService).findAll(org.mockito.ArgumentMatchers.eq(Sport.BASKETBALL),
                any(), any(), any(), any());
    }
}
