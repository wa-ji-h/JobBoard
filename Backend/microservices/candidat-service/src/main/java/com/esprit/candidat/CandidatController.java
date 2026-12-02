package com.esprit.candidat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint de demonstration utilise pour verifier le routage via l'API Gateway
 * et le load balancing entre plusieurs instances.
 */
@RestController
@Tag(name = "Candidats", description = "Données des candidats")
public class CandidatController {

    @Value("${server.port:8081}")
    private String port;

    private final CandidateRepository candidates;

    public CandidatController(CandidateRepository candidates) {
        this.candidates = candidates;
    }

    @GetMapping("/candidats")
    public Map<String, Object> lister() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("service", "CANDIDAT-SERVICE");
        response.put("message", "Liste des candidats");
        response.put("port", port);
        return response;
    }

    @GetMapping({"/candidats/{id}", "/mic1/candidates/{id}"})
    public CandidateDto detail(@PathVariable Long id) {
        return candidates.findById(id)
                .map(CandidateEntity::toDto)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidat " + id + " introuvable"));
    }
}
