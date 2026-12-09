
package com.esprit.job;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class JobDataInitializer {

    @Bean
    CommandLineRunner initializeJobs(JobRepository jobs) {
        return args -> {
            if (jobs.count() == 0) {

                jobs.save(new JobEntity(
                        null,
                        "Développeur Java",
                        "Développement d’applications avec Spring Boot.",
                        true,
                        LocalDate.now().minusDays(7)
                ));

                jobs.save(new JobEntity(
                        null,
                        "Ingénieur logiciel",
                        "Conception et maintenance de services distribués.",
                        true,
                        LocalDate.now().minusDays(2)
                ));

                System.out.println("Jobs initialisés avec succès !");
            }
        };
    }
}
