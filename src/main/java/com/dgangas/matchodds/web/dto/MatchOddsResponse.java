package com.dgangas.matchodds.web.dto;

import com.dgangas.matchodds.domain.MatchOdds;

import java.math.BigDecimal;

public record MatchOddsResponse(Long id, Long matchId, String specifier, BigDecimal odd) {

    public static MatchOddsResponse from(MatchOdds odds) {
        return new MatchOddsResponse(odds.getId(), odds.getMatch().getId(), odds.getSpecifier(), odds.getOdd());
    }
}
