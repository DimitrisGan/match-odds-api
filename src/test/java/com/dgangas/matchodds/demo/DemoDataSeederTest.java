package com.dgangas.matchodds.demo;

import com.dgangas.matchodds.domain.Sport;
import com.dgangas.matchodds.repository.MatchRepository;
import com.dgangas.matchodds.service.MatchService;
import com.dgangas.matchodds.web.dto.MatchOddsRequest;
import com.dgangas.matchodds.web.dto.MatchRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemoDataSeederTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchService matchService;

    @InjectMocks
    private DemoDataSeeder seeder;

    @Test
    void seedsAnEmptyDatabaseThroughTheService() {
        when(matchRepository.count()).thenReturn(0L);

        seeder.run(null);

        int expected = DemoDataSeeder.demoMatches(LocalDate.now()).size();
        verify(matchService, times(expected)).create(any(MatchRequest.class));
    }

    @Test
    void doesNothingWhenMatchesAlreadyExist() {
        when(matchRepository.count()).thenReturn(1L);

        seeder.run(null);

        verify(matchService, never()).create(any());
    }

    @Test
    void sampleDataFollowsTheApiRules() {
        List<MatchRequest> matches = DemoDataSeeder.demoMatches(LocalDate.of(2026, 1, 15));

        assertThat(matches).hasSizeGreaterThan(10);
        assertThat(matches).extracting(MatchRequest::sport).contains(Sport.FOOTBALL, Sport.BASKETBALL);
        assertThat(matches).allSatisfy(match -> {
            assertThat(match.teamA()).isNotEqualToIgnoringCase(match.teamB());
            assertThat(match.odds()).extracting(MatchOddsRequest::specifier).doesNotHaveDuplicates();
            assertThat(match.odds()).allSatisfy(odd -> assertThat(odd.odd()).isGreaterThan(BigDecimal.ONE));
        });
    }
}
