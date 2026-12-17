package com.example.mlregistry.controller;

import com.example.mlregistry.dao.ModelRepository;
import com.example.mlregistry.model.ListResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final ModelRepository modelRepository;

    public TagController(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    /** Liste paginée des tags distincts, par ordre alphabétique. */
    @GetMapping
    public ListResponse<String> list(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.unsorted(page, limit);
        return ListResponse.of(modelRepository.findAllTags(pageable), tag -> tag, page, limit);
    }
}