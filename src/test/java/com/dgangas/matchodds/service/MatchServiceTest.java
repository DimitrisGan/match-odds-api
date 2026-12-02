package com.dgangas.matchodds.service;

import com.dgangas.matchodds.model.MatchEntity;
import com.dgangas.matchodds.model.Sport;
import com.dgangas.matchodds.exception.DuplicateSpecifierException;
import com.dgangas.matchodds.exception.ResourceNotFoundException;
import com.dgangas.matchodds.repository.MatchRepository;
import com.dgangas.matchodds.web.dto.MatchOddsRequest;
import com.dgangas.matchodds.web.dto.MatchRequest;
import com.dgangas.matchodds.web.dto.MatchResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchService matchService;

    @Test
    void createDefaultsDescriptionToTeamNamesAndAttachesOdds() {
        when(matchRepository.save(any(MatchEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        MatchRequest request = request(null, " OSFP ", "PAO",
                List.of(new MatchOddsRequest("1", new BigDecimal("1.80")),
                        new MatchOddsRequest("X", new BigDecimal("3.20"))));

        MatchResponse response = matchService.create(request);

        ArgumentCaptor<MatchEntity> saved = ArgumentCaptor.forClass(MatchEntity.class);
        verify(matchRepository).save(saved.capture());
        assertThat(saved.getValue().getDescription()).isEqualTo("OSFP-PAO");
        assertThat(saved.getValue().getTeamA()).isEqualTo("OSFP");
        assertThat(saved.getValue().getOdds()).allSatisfy(odds -> assertThat(odds.getMatch()).isSameAs(saved.getValue()));
        assertThat(response.odds()).extracting("specifier").containsExactly("1", "X");
    }

    @Test
    void createRejectsTheSameSpecifierTwice() {
        MatchRequest request = request("Derby", "OSFP", "PAO",
                List.of(new MatchOddsRequest("X", new BigDecimal("3.20")),
                        new MatchOddsRequest(" X ", new BigDecimal("3.10"))));

        assertThatThrownBy(() -> matchService.create(request))
                .isInstanceOf(DuplicateSpecifierException.class);
        verify(matchRepository, never()).save(any());
    }

    @Test
    void updateOfMissingMatchThrowsNotFound() {
        when(matchRepository.findWithOddsById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.update(42L, request("Derby", "OSFP", "PAO", null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void deleteOfMissingMatchThrowsNotFound() {
        when(matchRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.delete(7L)).isInstanceOf(ResourceNotFoundException.class);
        verify(matchRepository, never()).delete(any(MatchEntity.class));
    }

    private static MatchRequest request(String description, String teamA, String teamB,
                                        List<MatchOddsRequest> odds) {
        return new MatchRequest(description, LocalDate.of(2021, 3, 31), LocalTime.NOON,
                teamA, teamB, Sport.FOOTBALL, odds);
    }
}
