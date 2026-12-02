package com.esprit.candidature.api;

import com.esprit.candidature.dto.Candidate;
import com.esprit.candidature.dto.CandidatureDetails;
import com.esprit.candidature.dto.CandidatureRequest;
import com.esprit.candidature.dto.CandidatureResponse;
import com.esprit.candidature.dto.CandidatureUpdateRequest;
import com.esprit.candidature.service.CandidatureService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
@Tag(name = "Candidatures", description = "Postuler à une offre d'emploi")
public class CandidatureController {

    private final CandidatureService candidatureService;

    public CandidatureController(CandidatureService candidatureService) {
        this.candidatureService = candidatureService;
    }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidate(@PathVariable Long id) {
        return candidatureService.getCandidate(id);
    }

    @GetMapping("/applications")
    public List<CandidatureResponse> list(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {
        return candidatureService.list(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureDetails getById(@PathVariable Long id) {
        return candidatureService.getDetails(id);
    }

    @PostMapping("/applications")
    public ResponseEntity<CandidatureResponse> create(@Valid @RequestBody CandidatureRequest request) {
        CandidatureResponse created = candidatureService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/applications/{id}")
    public CandidatureResponse update(
            @PathVariable Long id,
            @RequestBody CandidatureUpdateRequest request) {
        return candidatureService.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        candidatureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
