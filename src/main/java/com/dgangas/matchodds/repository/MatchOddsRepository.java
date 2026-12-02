package com.dgangas.matchodds.repository;

import com.dgangas.matchodds.model.MatchOddsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatchOddsRepository extends JpaRepository<MatchOddsEntity, Long> {

    List<MatchOddsEntity> findByMatchIdOrderById(Long matchId);

    Optional<MatchOddsEntity> findByIdAndMatchId(Long id, Long matchId);

    boolean existsByMatchIdAndSpecifier(Long matchId, String specifier);

    boolean existsByMatchIdAndSpecifierAndIdNot(Long matchId, String specifier, Long id);
}
