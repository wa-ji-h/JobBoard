package com.esprit.candidature.dto;

public record CandidatureDetails(
        CandidatureResponse candidature,
        Candidate candidate,
        JobResponse job) {
}
