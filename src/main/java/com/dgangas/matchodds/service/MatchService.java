package com.dgangas.matchodds.service;

import com.dgangas.matchodds.model.MatchEntity;
import com.dgangas.matchodds.model.MatchOddsEntity;
import com.dgangas.matchodds.model.Sport;
import com.dgangas.matchodds.exception.DuplicateSpecifierException;
import com.dgangas.matchodds.exception.ResourceNotFoundException;
import com.dgangas.matchodds.repository.MatchRepository;
import com.dgangas.matchodds.web.dto.MatchOddsRequest;
import com.dgangas.matchodds.web.dto.MatchRequest;
import com.dgangas.matchodds.web.dto.MatchResponse;
import com.dgangas.matchodds.web.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.dgangas.matchodds.repository.MatchSpecifications.hasSport;
import static com.dgangas.matchodds.repository.MatchSpecifications.involvesTeam;
import static com.dgangas.matchodds.repository.MatchSpecifications.onOrAfter;
import static com.dgangas.matchodds.repository.MatchSpecifications.onOrBefore;

@Service
@Transactional(readOnly = true)
public class MatchService {

    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public PageResponse<MatchResponse> findAll(Sport sport, LocalDate from, LocalDate to, String team,
                                               Pageable pageable) {
        Specification<MatchEntity> filter = Specification.allOf(
                hasSport(sport), onOrAfter(from), onOrBefore(to), involvesTeam(team));
        Page<MatchEntity> page = matchRepository.findAll(filter, pageable);
        return PageResponse.from(page, MatchResponse::summary);
    }

    public MatchResponse findById(Long id) {
        return matchRepository.findWithOddsById(id)
                .map(MatchResponse::withOdds)
                .orElseThrow(() -> ResourceNotFoundException.match(id));
    }

    @Transactional
    public MatchResponse create(MatchRequest request) {
        String teamA = request.teamA().trim();
        String teamB = request.teamB().trim();
        MatchEntity match = new MatchEntity(descriptionOf(request, teamA, teamB), request.matchDate(),
                request.matchTime(), teamA, teamB, request.sport());

        List<MatchOddsRequest> odds = request.odds() == null ? List.of() : request.odds();
        Set<String> seen = new HashSet<>();
        for (MatchOddsRequest oddsRequest : odds) {
            String specifier = oddsRequest.specifier().trim();
            if (!seen.add(specifier)) {
                throw new DuplicateSpecifierException(specifier);
            }
            match.addOdds(new MatchOddsEntity(specifier, oddsRequest.odd()));
        }

        return MatchResponse.withOdds(matchRepository.save(match));
    }

    @Transactional
    public MatchResponse update(Long id, MatchRequest request) {
        MatchEntity match = matchRepository.findWithOddsById(id)
                .orElseThrow(() -> ResourceNotFoundException.match(id));
        String teamA = request.teamA().trim();
        String teamB = request.teamB().trim();
        match.update(descriptionOf(request, teamA, teamB), request.matchDate(), request.matchTime(),
                teamA, teamB, request.sport());
        return MatchResponse.withOdds(match);
    }

    @Transactional
    public void delete(Long id) {
        MatchEntity match = matchRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.match(id));
        matchRepository.delete(match);
    }

    private static String descriptionOf(MatchRequest request, String teamA, String teamB) {
        String description = request.description();
        return description == null || description.isBlank() ? teamA + "-" + teamB : description.trim();
    }
}
