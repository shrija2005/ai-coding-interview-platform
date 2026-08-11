package com.aiinterview.platform.problems.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "test_cases")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TestCase {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(nullable = false, columnDefinition = "text")
    private String input;

    @Column(name = "expected_output", nullable = false, columnDefinition = "text")
    private String expectedOutput;

    @Column(name = "is_sample", nullable = false)
    private boolean sample = false;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    public TestCase(Problem problem, String input, String expectedOutput, boolean sample, int displayOrder) {
        this.problem = problem;
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.sample = sample;
        this.displayOrder = displayOrder;
    }
}
