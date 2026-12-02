package com.esprit.candidature.entity;

import com.esprit.candidature.dto.CandidatureResponse;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(
        name = "candidatures",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_candidature_candidate_job",
                columnNames = {"candidate_id", "job_id"}))
public class CandidatureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(nullable = false)
    private String motivation;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    protected CandidatureEntity() {
    }

    public CandidatureEntity(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.motivation = motivation;
        this.applicationDate = applicationDate;
    }

    public Long getId() {
        return id;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public Long getJobId() {
        return jobId;
    }

    public String getMotivation() {
        return motivation;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public CandidatureResponse toResponse() {
        return new CandidatureResponse(id, candidateId, jobId, motivation, applicationDate);
    }
}
