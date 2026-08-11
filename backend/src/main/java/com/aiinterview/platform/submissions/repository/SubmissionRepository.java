package com.aiinterview.platform.submissions.repository;

import com.aiinterview.platform.submissions.entity.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    Page<Submission> findByUserIdAndProblemIdOrderByCreatedAtDesc(UUID userId, UUID problemId, Pageable pageable);
    Page<Submission> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
