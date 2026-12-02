package com.dgangas.matchodds.repository;

import com.dgangas.matchodds.domain.MatchOdds;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatchOddsRepository extends JpaRepository<MatchOdds, Long> {

    List<MatchOdds> findByMatchIdOrderById(Long matchId);

    Optional<MatchOdds> findByIdAndMatchId(Long id, Long matchId);

    boolean existsByMatchIdAndSpecifier(Long matchId, String specifier);

    boolean existsByMatchIdAndSpecifierAndIdNot(Long matchId, String specifier, Long id);
}
