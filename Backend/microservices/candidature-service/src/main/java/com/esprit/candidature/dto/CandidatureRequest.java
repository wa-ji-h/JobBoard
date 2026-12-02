package com.esprit.candidature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CandidatureRequest(
        @NotNull Long candidateId,
        @NotNull Long jobId,
        @NotBlank String motivation,
        LocalDate applicationDate) {
}
