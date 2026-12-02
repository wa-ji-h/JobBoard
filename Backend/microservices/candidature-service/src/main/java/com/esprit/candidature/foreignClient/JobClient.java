package com.esprit.candidature.foreignClient;

import com.esprit.candidature.dto.JobResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "job-service", path = "/api/jobs")
public interface JobClient {

    @GetMapping("/{id}")
    JobResponse findById(@PathVariable("id") Long id);
}
