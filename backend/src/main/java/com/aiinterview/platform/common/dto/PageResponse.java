package com.aiinterview.platform.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(List<T> data, Meta meta) {

    public record Meta(int page, int size, long totalElements, int totalPages) {}

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                new Meta(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages())
        );
    }
}
