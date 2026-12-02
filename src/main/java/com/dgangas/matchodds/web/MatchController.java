package com.dgangas.matchodds.web;

import com.dgangas.matchodds.domain.Sport;
import com.dgangas.matchodds.service.MatchService;
import com.dgangas.matchodds.web.dto.MatchRequest;
import com.dgangas.matchodds.web.dto.MatchResponse;
import com.dgangas.matchodds.web.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/matches")
@Tag(name = "Matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    @Operation(summary = "List matches, optionally filtered by sport, date range and team")
    public PageResponse<MatchResponse> list(
            @RequestParam(required = false) Sport sport,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String team,
            @PageableDefault(size = 20, sort = {"matchDate", "matchTime"}, direction = Sort.Direction.ASC)
            Pageable pageable) {
        return matchService.findAll(sport, from, to, team, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a match together with its odds")
    public MatchResponse get(@PathVariable Long id) {
        return matchService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a match, optionally with its odds")
    public ResponseEntity<MatchResponse> create(@Valid @RequestBody MatchRequest request) {
        MatchResponse created = matchService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace the fields of a match (odds are managed separately)")
    public MatchResponse update(@PathVariable Long id, @Valid @RequestBody MatchRequest request) {
        return matchService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a match and all of its odds")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matchService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
