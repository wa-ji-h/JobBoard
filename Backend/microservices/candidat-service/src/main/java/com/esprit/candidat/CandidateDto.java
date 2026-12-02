package com.esprit.candidat;

public record CandidateDto(
        Long id,
        String firstname,
        String lastname,
        String email,
        AddressDto address) {
}
