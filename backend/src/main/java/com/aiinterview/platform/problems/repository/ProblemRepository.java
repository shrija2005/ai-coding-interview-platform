package com.aiinterview.platform.problems.repository;

import com.aiinterview.platform.problems.entity.Difficulty;
import com.aiinterview.platform.problems.entity.Problem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProblemRepository extends JpaRepository<Problem, UUID> {

    Optional<Problem> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
            select p from Problem p
            where (:difficulty is null or p.difficulty = :difficulty)
              and (:tag is null or :tag = any(p.tags))
              and (:company is null or :company = any(p.companies))
            """)
    Page<Problem> search(@Param("difficulty") Difficulty difficulty,
                          @Param("tag") String tag,
                          @Param("company") String company,
                          Pageable pageable);
}
