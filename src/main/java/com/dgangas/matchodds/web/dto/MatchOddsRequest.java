package com.dgangas.matchodds.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MatchOddsRequest(

        @Schema(description = "Market outcome, e.g. 1, X, 2", example = "X")
        @NotBlank @Size(max = 20)
        String specifier,

        @Schema(description = "Decimal odd, must be greater than 1", example = "1.5")
        @NotNull @DecimalMin(value = "1.0", inclusive = false) @Digits(integer = 5, fraction = 3)
        BigDecimal odd
) {
}
