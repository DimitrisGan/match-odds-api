package com.dgangas.matchodds.repository;

import com.dgangas.matchodds.domain.Match;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long>, JpaSpecificationExecutor<Match> {

    @EntityGraph(attributePaths = "odds")
    @Query("select m from Match m where m.id = :id")
    Optional<Match> findWithOddsById(@Param("id") Long id);
}
