package com.example.mlregistry.dao;

import com.example.mlregistry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EvaluationRepository extends JpaRepository<Evaluation, UUID> {

    @Override
    @EntityGraph(attributePaths = "author")
    Page<Evaluation> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Page<Evaluation> findByModelId(UUID modelId, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Page<Evaluation> findByAuthorId(UUID authorId, Pageable pageable);
}