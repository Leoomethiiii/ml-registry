package com.example.mlregistry.model;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/** Structure commune à toutes les listes : data, total, page, limit. */
public record ListResponse<T>(List<T> data, long total, int page, int limit) {

    /** Construit la réponse à partir d'une page Spring Data et d'une fonction de conversion. */
    public static <E, T> ListResponse<T> of(Page<E> result, Function<E, T> converter, int page, int limit) {
        List<T> data = result.getContent().stream().map(converter).toList();
        return new ListResponse<>(data, result.getTotalElements(), page, limit);
    }
}