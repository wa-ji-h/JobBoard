package com.esprit.job;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint de demonstration utilise pour verifier le routage via l'API Gateway
 * et le load balancing entre plusieurs instances.
 */
@RestController
@Tag(name = "Offres d'emploi", description = "Consulter et mettre à jour les offres")
public class JobController {

    @Value("${server.port:8082}")
    private String port;

    private final JobRepository jobs;

    public JobController(JobRepository jobs) {
        this.jobs = jobs;
    }

    @GetMapping("/jobs")
    public Map<String, Object> lister() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("service", "JOB-SERVICE");
        response.put("message", "Liste des offres d'emploi");
        response.put("port", port);
        return response;
    }

    @GetMapping({"/jobs/{id}", "/api/jobs/{id}"})
    public JobDto detail(@PathVariable Long id) {
        return findJob(id).toDto();
    }

    @GetMapping("/api/jobs")
    public Iterable<JobDto> listJobs() {
        return jobs.findAll().stream().map(JobEntity::toDto).toList();
    }

    @PatchMapping("/api/jobs/{id}/availability")
    @Transactional
    public JobDto updateAvailability(
            @PathVariable Long id,
            @RequestParam boolean available) {
        JobEntity job = findJob(id);
        job.setAvailable(available);
        return job.toDto();
    }

    private JobEntity findJob(Long id) {
        return jobs.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offre " + id + " introuvable"));
    }
}
