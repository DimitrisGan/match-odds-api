package com.dgangas.matchodds.web.dto;

import com.dgangas.matchodds.model.MatchOddsEntity;

import java.math.BigDecimal;

public record MatchOddsResponse(Long id, Long matchId, String specifier, BigDecimal odd) {

    public static MatchOddsResponse from(MatchOddsEntity odds) {
        return new MatchOddsResponse(odds.getId(), odds.getMatch().getId(), odds.getSpecifier(),
                odds.getOdd().stripTrailingZeros());
    }
}
