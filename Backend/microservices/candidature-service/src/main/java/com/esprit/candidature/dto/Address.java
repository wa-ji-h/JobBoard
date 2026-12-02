package com.esprit.candidature.dto;

public record Address(
        Long id,
        String street,
        String houseNumber,
        String zipCode,
        Long candidateId) {
}
