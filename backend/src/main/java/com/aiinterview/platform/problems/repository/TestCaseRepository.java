package com.aiinterview.platform.problems.repository;

import com.aiinterview.platform.problems.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TestCaseRepository extends JpaRepository<TestCase, UUID> {
    List<TestCase> findByProblemIdOrderByDisplayOrderAsc(UUID problemId);
}
