
package com.esprit.job;

import com.esprit.job.producer.JobProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Tag(name = "Offres d'emploi", description = "Consulter et mettre à jour les offres")
public class JobController {

    @Value("${server.port:8082}")
    private String port;

    private final JobRepository jobs;
    private final JobProducer producer;

    public JobController(JobRepository jobs, JobProducer producer) {
        this.jobs = jobs;
        this.producer = producer;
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
        return jobs.findAll().stream()
                .map(JobEntity::toDto)
                .toList();
    }


    @PostMapping("/api/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobDto create(@RequestBody JobDto jobDto) {

        JobEntity job = new JobEntity(
                null,
                jobDto.name(),
                jobDto.description(),
                true,
                LocalDate.now()
        );

        // Enregistrer le Job dans MySQL
        JobEntity savedJob = jobs.save(job);

        // Appeler le Producer
        producer.sendMessage(savedJob);

        return savedJob.toDto();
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
                        HttpStatus.NOT_FOUND,
                        "Offre " + id + " introuvable"));
    }
}
