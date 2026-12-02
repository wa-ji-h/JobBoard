package com.esprit.candidature.repository;

import com.esprit.candidature.entity.CandidatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidatureRepository extends JpaRepository<CandidatureEntity, Long> {

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    Optional<CandidatureEntity> findByCandidateIdAndJobId(Long candidateId, Long jobId);

    List<CandidatureEntity> findByCandidateId(Long candidateId);

    List<CandidatureEntity> findByJobId(Long jobId);
}
