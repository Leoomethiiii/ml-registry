package com.example.mlregistry.controller;

import com.example.mlregistry.dao.ModelRepository;
import com.example.mlregistry.dao.UserRepository;
import com.example.mlregistry.exception.BodyNotValidException;
import com.example.mlregistry.exception.ParamsNotValidException;
import com.example.mlregistry.exception.ResourceNotFoundException;
import com.example.mlregistry.model.IdResponse;
import com.example.mlregistry.model.ListResponse;
import com.example.mlregistry.model.Model;
import com.example.mlregistry.model.ModelDto;
import com.example.mlregistry.model.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ModelController {

    private static final String DATE_PROPERTY = "publishDate";
    private static final int MAX_TAG_LENGTH = 50;

    private final ModelRepository modelRepository;
    private final UserRepository userRepository;

    public ModelController(ModelRepository modelRepository, UserRepository userRepository) {
        this.modelRepository = modelRepository;
        this.userRepository = userRepository;
    }

    /** Liste paginée, triée par date de publication (la plus récente d'abord). */
    @GetMapping("/models")
    public ListResponse<ModelDto.Preview> list(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.of(page, limit, DATE_PROPERTY);
        return ListResponse.of(modelRepository.findAll(pageable), ModelDto.Preview::from, page, limit);
    }

    @GetMapping("/users/{id}/models")
    public ListResponse<ModelDto.Preview> listByUser(
            @PathVariable("id") UUID id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.of(page, limit, DATE_PROPERTY);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User with id " + id + " not found");
        }
        Page<Model> result = modelRepository.findByOwnerId(id, pageable);
        return ListResponse.of(result, ModelDto.Preview::from, page, limit);
    }

    /** Le tag est normalisé comme à la création : CNN et cnn donnent le même résultat. */
    @GetMapping("/tags/{tag}/models")
    public ListResponse<ModelDto.Preview> listByTag(
            @PathVariable("tag") String tag,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.of(page, limit, DATE_PROPERTY);
        String normalized = tag.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.length() > MAX_TAG_LENGTH) {
            throw new ParamsNotValidException(
                    "Parameter 'tag' must contain between 1 and " + MAX_TAG_LENGTH + " characters");
        }
        Page<Model> result = modelRepository.findAllByTag(normalized, pageable);
        return ListResponse.of(result, ModelDto.Preview::from, page, limit);
    }

    @GetMapping("/models/{id}")
    public ModelDto.Full get(@PathVariable("id") UUID id) {
        return ModelDto.Full.from(findOrThrow(id));
    }

    @PostMapping("/models")
    @Transactional
    public ResponseEntity<ModelDto.Full> create(@Valid @RequestBody ModelDto.Create dto) {
        User owner = userRepository.findById(dto.owner())
                .orElseThrow(() -> new BodyNotValidException(
                        "Owner with id " + dto.owner() + " does not exist"));
        Model saved = modelRepository.save(dto.toEntity(owner));
        return ResponseEntity.created(URI.create("/api/models/" + saved.getId()))
                .body(ModelDto.Full.from(saved));
    }

    /** Mise à jour partielle. Le owner ne peut pas être modifié. */
    @PatchMapping("/models/{id}")
    @Transactional
    public ModelDto.Full update(@PathVariable("id") UUID id, @Valid @RequestBody ModelDto.Update dto) {
        Model model = findOrThrow(id);
        if (dto.owner() != null) {
            throw new BodyNotValidException("The owner of a model cannot be modified");
        }
        dto.applyTo(model);
        return ModelDto.Full.from(model);
    }

    /** Les évaluations et les tags du modèle sont supprimés par la base (ON DELETE CASCADE). */
    @DeleteMapping("/models/{id}")
    @Transactional
    public IdResponse delete(@PathVariable("id") UUID id) {
        modelRepository.delete(findOrThrow(id));
        return new IdResponse(id);
    }

    private Model findOrThrow(UUID id) {
        return modelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model with id " + id + " not found"));
    }
}