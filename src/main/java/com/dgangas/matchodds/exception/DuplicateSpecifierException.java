package com.dgangas.matchodds.exception;

public class DuplicateSpecifierException extends RuntimeException {

    public DuplicateSpecifierException(String specifier) {
        super("Specifier '" + specifier + "' already exists for this match");
    }
}
