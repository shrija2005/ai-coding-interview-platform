package com.aiinterview.platform.interviews.repository;

import com.aiinterview.platform.interviews.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, UUID> {
}
