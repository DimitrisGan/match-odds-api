package com.dgangas.matchodds.repository;

import com.dgangas.matchodds.model.MatchEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MatchRepository extends JpaRepository<MatchEntity, Long>, JpaSpecificationExecutor<MatchEntity> {

    @EntityGraph(attributePaths = "odds")
    @Query("select m from MatchEntity m where m.id = :id")
    Optional<MatchEntity> findWithOddsById(@Param("id") Long id);
}
