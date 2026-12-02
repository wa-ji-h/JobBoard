package com.esprit.candidature.service;

import com.esprit.candidature.dto.Candidate;
import com.esprit.candidature.dto.CandidatureRequest;
import com.esprit.candidature.dto.JobResponse;
import com.esprit.candidature.entity.CandidatureEntity;
import com.esprit.candidature.exception.ConflictException;
import com.esprit.candidature.exception.InvalidApplicationException;
import com.esprit.candidature.repository.CandidatureRepository;
import com.esprit.candidature.foreignClient.CandidatClient;
import com.esprit.candidature.foreignClient.JobClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CandidatureServiceTests {

    @Mock
    private CandidatureRepository candidatures;

    @Mock
    private CandidatClient candidatClient;

    @Mock
    private JobClient jobClient;

    @InjectMocks
    private CandidatureService candidatureService;

    @Test
    void createsApplicationWhenCandidateAndJobExist() {
        when(candidatClient.findById(1L)).thenReturn(
                new Candidate(1L, "Badia", "Abouhdid", "badia@example.com", null));
        when(jobClient.findById(1L)).thenReturn(
                new JobResponse(1L, "Développeur Java", "Description", true, LocalDate.now()));
        when(candidatures.existsByCandidateIdAndJobId(1L, 1L)).thenReturn(false);
        when(candidatures.save(any(CandidatureEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = candidatureService.create(new CandidatureRequest(1L, 1L, "  Motivation  ", null));

        assertEquals(1L, result.candidateId());
        assertEquals(1L, result.jobId());
        assertEquals("Motivation", result.motivation());
        assertEquals(LocalDate.now(), result.applicationDate());
        verify(candidatures).save(any(CandidatureEntity.class));
    }

    @Test
    void rejectsUnavailableJob() {
        when(candidatClient.findById(1L)).thenReturn(
                new Candidate(1L, "Badia", "Abouhdid", "badia@example.com", null));
        when(jobClient.findById(1L)).thenReturn(
                new JobResponse(1L, "Développeur Java", "Description", false, LocalDate.now()));

        assertThrows(ConflictException.class,
                () -> candidatureService.create(new CandidatureRequest(1L, 1L, "Motivation", null)));
        verify(candidatures, never()).save(any(CandidatureEntity.class));
    }

    @Test
    void rejectsDuplicateApplication() {
        when(candidatClient.findById(1L)).thenReturn(
                new Candidate(1L, "Badia", "Abouhdid", "badia@example.com", null));
        when(jobClient.findById(1L)).thenReturn(
                new JobResponse(1L, "Développeur Java", "Description", true, LocalDate.now()));
        when(candidatures.existsByCandidateIdAndJobId(1L, 1L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> candidatureService.create(new CandidatureRequest(1L, 1L, "Motivation", null)));
        verify(candidatures, never()).save(any(CandidatureEntity.class));
    }

    @Test
    void rejectsFutureApplicationDate() {
        assertThrows(InvalidApplicationException.class,
                () -> candidatureService.create(new CandidatureRequest(
                        1L, 1L, "Motivation", LocalDate.now().plusDays(1))));
        verify(candidatClient, never()).findById(1L);
    }
}
