package com.example.mlregistry.dao;

import com.example.mlregistry.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ModelRepository extends JpaRepository<Model, UUID> {

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<Model> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    Page<Model> findByOwnerId(UUID ownerId, Pageable pageable);

    /** Modèles portant un tag donné (le tag est déjà normalisé par le controller). */
    @EntityGraph(attributePaths = "owner")
    @Query(value = "select m from Model m join m.tags t where t = :tag",
            countQuery = "select count(m) from Model m join m.tags t where t = :tag")
    Page<Model> findAllByTag(@Param("tag") String tag, Pageable pageable);

    /** Tags distincts de tous les modèles, par ordre alphabétique. */
    @Query(value = "select distinct t from Model m join m.tags t order by t",
            countQuery = "select count(distinct t) from Model m join m.tags t")
    Page<String> findAllTags(Pageable pageable);
}