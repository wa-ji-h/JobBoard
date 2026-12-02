package com.esprit.candidature.foreignClient;

import com.esprit.candidature.dto.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "candidat-service", path = "/mic1/candidates")
public interface CandidatClient {

    @GetMapping("/{id}")
    Candidate findById(@PathVariable("id") Long id);
}
