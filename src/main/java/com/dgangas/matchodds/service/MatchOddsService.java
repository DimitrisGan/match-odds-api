package com.dgangas.matchodds.service;

import com.dgangas.matchodds.model.MatchEntity;
import com.dgangas.matchodds.model.MatchOddsEntity;
import com.dgangas.matchodds.exception.DuplicateSpecifierException;
import com.dgangas.matchodds.exception.ResourceNotFoundException;
import com.dgangas.matchodds.repository.MatchOddsRepository;
import com.dgangas.matchodds.repository.MatchRepository;
import com.dgangas.matchodds.web.dto.MatchOddsRequest;
import com.dgangas.matchodds.web.dto.MatchOddsResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MatchOddsService {

    private final MatchRepository matchRepository;
    private final MatchOddsRepository oddsRepository;

    public MatchOddsService(MatchRepository matchRepository, MatchOddsRepository oddsRepository) {
        this.matchRepository = matchRepository;
        this.oddsRepository = oddsRepository;
    }

    public List<MatchOddsResponse> findAll(Long matchId) {
        requireMatchExists(matchId);
        return oddsRepository.findByMatchIdOrderById(matchId).stream()
                .map(MatchOddsResponse::from)
                .toList();
    }

    public MatchOddsResponse findById(Long matchId, Long oddsId) {
        return MatchOddsResponse.from(getOdds(matchId, oddsId));
    }

    @Transactional
    public MatchOddsResponse create(Long matchId, MatchOddsRequest request) {
        MatchEntity match = matchRepository.findById(matchId)
                .orElseThrow(() -> ResourceNotFoundException.match(matchId));
        String specifier = request.specifier().trim();
        if (oddsRepository.existsByMatchIdAndSpecifier(matchId, specifier)) {
            throw new DuplicateSpecifierException(specifier);
        }
        MatchOddsEntity odds = new MatchOddsEntity(specifier, request.odd());
        match.addOdds(odds);
        return MatchOddsResponse.from(oddsRepository.save(odds));
    }

    @Transactional
    public MatchOddsResponse update(Long matchId, Long oddsId, MatchOddsRequest request) {
        MatchOddsEntity odds = getOdds(matchId, oddsId);
        String specifier = request.specifier().trim();
        if (oddsRepository.existsByMatchIdAndSpecifierAndIdNot(matchId, specifier, oddsId)) {
            throw new DuplicateSpecifierException(specifier);
        }
        odds.update(specifier, request.odd());
        return MatchOddsResponse.from(odds);
    }

    @Transactional
    public void delete(Long matchId, Long oddsId) {
        oddsRepository.delete(getOdds(matchId, oddsId));
    }

    private MatchOddsEntity getOdds(Long matchId, Long oddsId) {
        requireMatchExists(matchId);
        return oddsRepository.findByIdAndMatchId(oddsId, matchId)
                .orElseThrow(() -> ResourceNotFoundException.odds(matchId, oddsId));
    }

    private void requireMatchExists(Long matchId) {
        if (!matchRepository.existsById(matchId)) {
            throw ResourceNotFoundException.match(matchId);
        }
    }
}
