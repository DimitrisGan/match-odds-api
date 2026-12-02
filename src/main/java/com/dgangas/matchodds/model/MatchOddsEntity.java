package com.dgangas.matchodds.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "match_odds",
        uniqueConstraints = @UniqueConstraint(name = "uk_match_odds_match_specifier",
                columnNames = {"match_id", "specifier"}))
public class MatchOddsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private MatchEntity match;

    @Column(nullable = false, length = 20)
    private String specifier;

    @Column(nullable = false, precision = 8, scale = 3)
    private BigDecimal odd;

    protected MatchOddsEntity() {
    }

    public MatchOddsEntity(String specifier, BigDecimal odd) {
        this.specifier = specifier;
        this.odd = odd;
    }

    public void update(String specifier, BigDecimal odd) {
        this.specifier = specifier;
        this.odd = odd;
    }

    void setMatch(MatchEntity match) {
        this.match = match;
    }

    public Long getId() {
        return id;
    }

    public MatchEntity getMatch() {
        return match;
    }

    public String getSpecifier() {
        return specifier;
    }

    public BigDecimal getOdd() {
        return odd;
    }
}
