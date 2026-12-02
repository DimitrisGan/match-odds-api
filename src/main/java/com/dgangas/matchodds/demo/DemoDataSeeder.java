package com.dgangas.matchodds.demo;

import com.dgangas.matchodds.domain.Sport;
import com.dgangas.matchodds.repository.MatchRepository;
import com.dgangas.matchodds.service.MatchService;
import com.dgangas.matchodds.web.dto.MatchOddsRequest;
import com.dgangas.matchodds.web.dto.MatchRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final MatchRepository matchRepository;
    private final MatchService matchService;

    public DemoDataSeeder(MatchRepository matchRepository, MatchService matchService) {
        this.matchRepository = matchRepository;
        this.matchService = matchService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (matchRepository.count() > 0) {
            log.info("Demo data skipped: the database already contains matches");
            return;
        }
        List<MatchRequest> matches = demoMatches(LocalDate.now());
        matches.forEach(matchService::create);
        log.info("Demo data loaded: {} matches", matches.size());
    }

    static List<MatchRequest> demoMatches(LocalDate today) {
        List<MatchRequest> matches = new ArrayList<>();

        matches.add(football(today.minusDays(3), "20:00", "OSFP", "PAO", "1.85", "3.40", "4.20"));
        matches.add(football(today.minusDays(2), "19:00", "AEK", "PAOK", "2.30", "3.20", "3.10"));
        matches.add(football(today.minusDays(1), "17:00", "ARIS", "OFI", "1.95", "3.30", "3.90"));
        matches.add(football(today, "21:30", "PAO", "AEK", "2.45", "3.10", "2.90"));
        matches.add(football(today.plusDays(1), "18:00", "PAOK", "ARIS", "1.70", "3.60", "5.00"));
        matches.add(football(today.plusDays(2), "20:30", "OFI", "OSFP", "5.50", "3.90", "1.62"));
        matches.add(football(today.plusDays(4), "19:30", "ATROMITOS", "VOLOS", "2.10", "3.25", "3.50"));
        matches.add(football(today.plusDays(6), "21:00", "OSFP", "AEK", "1.95", "3.50", "3.80"));
        matches.add(football(today.plusDays(9), "17:30", "PAOK", "PAO", "2.20", "3.30", "3.20"));

        matches.add(basketball(today.minusDays(2), "21:15", "OSFP", "PAO", "1.75", "2.05"));
        matches.add(basketball(today.plusDays(1), "20:00", "AEK", "PROMITHEAS", "1.60", "2.30"));
        matches.add(basketball(today.plusDays(3), "19:00", "PAOK", "ARIS", "1.90", "1.90"));
        matches.add(basketball(today.plusDays(5), "21:45", "PAO", "AEK", "1.45", "2.75"));
        matches.add(basketball(today.plusDays(8), "18:30", "PERISTERI", "OSFP", "3.10", "1.35"));

        return matches;
    }

    private static MatchRequest football(LocalDate date, String time, String teamA, String teamB,
                                         String home, String draw, String away) {
        return new MatchRequest(null, date, LocalTime.parse(time), teamA, teamB, Sport.FOOTBALL,
                List.of(odd("1", home), odd("X", draw), odd("2", away)));
    }

    private static MatchRequest basketball(LocalDate date, String time, String teamA, String teamB,
                                           String home, String away) {
        return new MatchRequest(null, date, LocalTime.parse(time), teamA, teamB, Sport.BASKETBALL,
                List.of(odd("1", home), odd("2", away)));
    }

    private static MatchOddsRequest odd(String specifier, String value) {
        return new MatchOddsRequest(specifier, new BigDecimal(value));
    }
}
