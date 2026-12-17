package com.example.mlregistry.controller;

import com.example.mlregistry.exception.ParamsNotValidException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Valide page/limit et construit le Pageable. */
public final class Pagination {

    public static final int MAX_LIMIT = 100;

    private Pagination() {
    }

    /**
     * Pagination triée par date décroissante.
     *
     * @param page         numéro de page, à partir de 1
     * @param limit        éléments par page, de 1 à 100
     * @param dateProperty propriété de tri (registerDate, publishDate...)
     */
    public static Pageable of(int page, int limit, String dateProperty) {
        validate(page, limit);
        // Le tri secondaire sur l'id garantit un ordre stable d'une page à l'autre
        Sort sort = Sort.by(Sort.Order.desc(dateProperty), Sort.Order.asc("id"));
        return PageRequest.of(page - 1, limit, sort);
    }

    /** Pagination sans tri : le tri est alors défini par la requête elle-même (ex. tags). */
    public static Pageable unsorted(int page, int limit) {
        validate(page, limit);
        return PageRequest.of(page - 1, limit);
    }

    private static void validate(int page, int limit) {
        if (page < 1) {
            throw new ParamsNotValidException("Parameter 'page' must be greater than or equal to 1");
        }
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new ParamsNotValidException("Parameter 'limit' must be between 1 and " + MAX_LIMIT);
        }
    }
}