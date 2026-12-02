package com.dgangas.matchodds.web;

import com.dgangas.matchodds.service.MatchOddsService;
import com.dgangas.matchodds.web.dto.MatchOddsRequest;
import com.dgangas.matchodds.web.dto.MatchOddsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/odds")
@Tag(name = "Match odds")
public class MatchOddsController {

    private final MatchOddsService oddsService;

    public MatchOddsController(MatchOddsService oddsService) {
        this.oddsService = oddsService;
    }

    @GetMapping
    @Operation(summary = "List the odds of a match")
    public List<MatchOddsResponse> list(@PathVariable Long matchId) {
        return oddsService.findAll(matchId);
    }

    @GetMapping("/{oddsId}")
    @Operation(summary = "Get one odd of a match")
    public MatchOddsResponse get(@PathVariable Long matchId, @PathVariable Long oddsId) {
        return oddsService.findById(matchId, oddsId);
    }

    @PostMapping
    @Operation(summary = "Add an odd to a match")
    public ResponseEntity<MatchOddsResponse> create(@PathVariable Long matchId,
                                                    @Valid @RequestBody MatchOddsRequest request) {
        MatchOddsResponse created = oddsService.create(matchId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{oddsId}")
    @Operation(summary = "Replace an odd of a match")
    public MatchOddsResponse update(@PathVariable Long matchId, @PathVariable Long oddsId,
                                    @Valid @RequestBody MatchOddsRequest request) {
        return oddsService.update(matchId, oddsId, request);
    }

    @DeleteMapping("/{oddsId}")
    @Operation(summary = "Delete an odd of a match")
    public ResponseEntity<Void> delete(@PathVariable Long matchId, @PathVariable Long oddsId) {
        oddsService.delete(matchId, oddsId);
        return ResponseEntity.noContent().build();
    }
}
