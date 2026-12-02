package com.dgangas.matchodds.web.dto;

import com.dgangas.matchodds.model.MatchEntity;
import com.dgangas.matchodds.model.Sport;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MatchResponse(
        Long id,
        String description,
        LocalDate matchDate,
        @JsonFormat(pattern = "HH:mm") LocalTime matchTime,
        String teamA,
        String teamB,
        Sport sport,
        List<MatchOddsResponse> odds
) {

    public static MatchResponse summary(MatchEntity match) {
        return of(match, null);
    }

    public static MatchResponse withOdds(MatchEntity match) {
        return of(match, match.getOdds().stream().map(MatchOddsResponse::from).toList());
    }

    private static MatchResponse of(MatchEntity match, List<MatchOddsResponse> odds) {
        return new MatchResponse(match.getId(), match.getDescription(), match.getMatchDate(),
                match.getMatchTime(), match.getTeamA(), match.getTeamB(), match.getSport(), odds);
    }
}
