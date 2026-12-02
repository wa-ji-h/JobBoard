package com.esprit.candidat;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CandidateDataInitializer {

    @Bean
    CommandLineRunner initializeCandidates(CandidateRepository candidates) {
        return args -> {
            if (candidates.count() == 0) {
                candidates.save(new CandidateEntity(
                        1L,
                        "Badia",
                        "Abouhdid",
                        "badia@example.com",
                        new CandidateAddress(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L)));
            }
        };
    }
}
