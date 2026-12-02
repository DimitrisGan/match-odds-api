package com.dgangas.matchodds.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException match(Long id) {
        return new ResourceNotFoundException("Match " + id + " not found");
    }

    public static ResourceNotFoundException odds(Long matchId, Long oddsId) {
        return new ResourceNotFoundException("Odds " + oddsId + " not found for match " + matchId);
    }
}
