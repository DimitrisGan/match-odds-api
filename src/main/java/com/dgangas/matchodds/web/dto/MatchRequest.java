package com.dgangas.matchodds.web.dto;

import com.dgangas.matchodds.domain.Sport;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MatchRequest(

        @Schema(description = "Defaults to \"TEAM_A-TEAM_B\" when omitted", example = "OSFP-PAO")
        @Size(max = 255)
        String description,

        @Schema(example = "2021-03-31")
        @NotNull
        LocalDate matchDate,

        @Schema(type = "string", example = "12:00")
        @NotNull
        LocalTime matchTime,

        @Schema(example = "OSFP")
        @NotBlank @Size(max = 100)
        String teamA,

        @Schema(example = "PAO")
        @NotBlank @Size(max = 100)
        String teamB,

        @Schema(example = "FOOTBALL")
        @NotNull
        Sport sport,

        @Schema(description = "Optional odds to create together with the match (ignored on update)")
        List<@Valid MatchOddsRequest> odds
) {

    @JsonIgnore
    @AssertTrue(message = "team_a and team_b must be different")
    public boolean isDistinctTeams() {
        return teamA == null || teamB == null || !teamA.trim().equalsIgnoreCase(teamB.trim());
    }
}
