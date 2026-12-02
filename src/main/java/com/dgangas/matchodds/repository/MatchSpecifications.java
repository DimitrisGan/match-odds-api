package com.dgangas.matchodds.repository;

import com.dgangas.matchodds.model.MatchEntity;
import com.dgangas.matchodds.model.Sport;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Locale;

public final class MatchSpecifications {

    private MatchSpecifications() {
    }

    public static Specification<MatchEntity> hasSport(Sport sport) {
        return (root, query, cb) -> {
            if (sport == null) return null;
            return cb.equal(root.get("sport"), sport);
        };
    }

    public static Specification<MatchEntity> onOrAfter(LocalDate from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("matchDate"), from);
    }

    public static Specification<MatchEntity> onOrBefore(LocalDate to) {
        return (root, query, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("matchDate"), to);
    }

    public static Specification<MatchEntity> involvesTeam(String team) {
        return (root, query, cb) -> {
            if (team == null || team.isBlank()) {
                return null;
            }
            String pattern = "%" + team.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("teamA")), pattern),
                    cb.like(cb.lower(root.get("teamB")), pattern));
        };
    }
}
