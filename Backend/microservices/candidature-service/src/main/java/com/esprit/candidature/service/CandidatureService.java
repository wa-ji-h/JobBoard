package com.esprit.candidature.service;

import com.esprit.candidature.dto.Candidate;
import com.esprit.candidature.dto.CandidatureDetails;
import com.esprit.candidature.dto.CandidatureRequest;
import com.esprit.candidature.dto.CandidatureResponse;
import com.esprit.candidature.dto.CandidatureUpdateRequest;
import com.esprit.candidature.dto.JobResponse;
import com.esprit.candidature.entity.CandidatureEntity;
import com.esprit.candidature.exception.ConflictException;
import com.esprit.candidature.exception.InvalidApplicationException;
import com.esprit.candidature.exception.ResourceNotFoundException;
import com.esprit.candidature.repository.CandidatureRepository;
import com.esprit.candidature.foreignClient.CandidatClient;
import com.esprit.candidature.foreignClient.JobClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CandidatureService {

    private final CandidatureRepository candidatures;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(
            CandidatureRepository candidatures,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this.candidatures = candidatures;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Transactional(readOnly = true)
    public List<CandidatureResponse> list(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) {
            return candidatures.findByCandidateIdAndJobId(candidateId, jobId)
                    .map(application -> List.of(application.toResponse()))
                    .orElseGet(List::of);
        }
        if (candidateId != null) {
            return candidatures.findByCandidateId(candidateId).stream()
                    .map(CandidatureEntity::toResponse)
                    .toList();
        }
        if (jobId != null) {
            return candidatures.findByJobId(jobId).stream()
                    .map(CandidatureEntity::toResponse)
                    .toList();
        }
        return candidatures.findAll().stream()
                .map(CandidatureEntity::toResponse)
                .toList();
    }

    public CandidatureDetails getDetails(Long id) {
        CandidatureEntity application = findCandidature(id);
        Candidate candidate = candidatClient.findById(application.getCandidateId());
        JobResponse job = jobClient.findById(application.getJobId());
        return new CandidatureDetails(application.toResponse(), candidate, job);
    }

    @Transactional
    public CandidatureResponse create(CandidatureRequest request) {
        LocalDate applicationDate = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();
        validateApplicationDate(applicationDate);

        candidatClient.findById(request.candidateId());
        JobResponse job = jobClient.findById(request.jobId());
        if (!job.available()) {
            throw new ConflictException("Cette offre n'accepte plus de candidatures");
        }
        if (candidatures.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ConflictException("Ce candidat a déjà postulé à cette offre");
        }

        CandidatureEntity application = new CandidatureEntity(
                request.candidateId(),
                request.jobId(),
                request.motivation().trim(),
                applicationDate);
        return candidatures.save(application).toResponse();
    }

    @Transactional
    public CandidatureResponse update(Long id, CandidatureUpdateRequest request) {
        if (request.motivation() == null && request.applicationDate() == null) {
            throw new InvalidApplicationException("Fournir au moins la motivation ou la date");
        }

        CandidatureEntity application = findCandidature(id);
        if (request.motivation() != null) {
            if (request.motivation().isBlank()) {
                throw new InvalidApplicationException("La motivation ne peut pas être vide");
            }
            application.setMotivation(request.motivation().trim());
        }
        if (request.applicationDate() != null) {
            validateApplicationDate(request.applicationDate());
            application.setApplicationDate(request.applicationDate());
        }
        return application.toResponse();
    }

    @Transactional
    public void delete(Long id) {
        candidatures.delete(findCandidature(id));
    }

    public Candidate getCandidate(Long id) {
        return candidatClient.findById(id);
    }

    private CandidatureEntity findCandidature(Long id) {
        return candidatures.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature " + id + " introuvable"));
    }

    private void validateApplicationDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new InvalidApplicationException("La date de candidature ne peut pas être dans le futur");
        }
    }
}
