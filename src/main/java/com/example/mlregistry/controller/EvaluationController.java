package com.example.mlregistry.controller;

import com.example.mlregistry.dao.EvaluationRepository;
import com.example.mlregistry.dao.ModelRepository;
import com.example.mlregistry.dao.UserRepository;
import com.example.mlregistry.exception.BodyNotValidException;
import com.example.mlregistry.exception.ResourceNotFoundException;
import com.example.mlregistry.model.Evaluation;
import com.example.mlregistry.model.EvaluationDto;
import com.example.mlregistry.model.IdResponse;
import com.example.mlregistry.model.ListResponse;
import com.example.mlregistry.model.Model;
import com.example.mlregistry.model.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class EvaluationController {

    private static final String DATE_PROPERTY = "publishDate";

    /** Métriques dont la valeur doit être comprise entre 0 et 1. Les autres (rmse, mae) : >= 0. */
    private static final Set<String> BOUNDED_METRICS = Set.of("accuracy", "f1", "auc");

    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    public EvaluationController(EvaluationRepository evaluationRepository,
                                UserRepository userRepository,
                                ModelRepository modelRepository) {
        this.evaluationRepository = evaluationRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    /** Liste paginée, triée par date de création (la plus récente d'abord). */
    @GetMapping("/evaluations")
    public ListResponse<EvaluationDto.Response> list(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.of(page, limit, DATE_PROPERTY);
        return ListResponse.of(evaluationRepository.findAll(pageable),
                EvaluationDto.Response::from, page, limit);
    }

    @GetMapping("/models/{id}/evaluations")
    public ListResponse<EvaluationDto.Response> listByModel(
            @PathVariable("id") UUID id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.of(page, limit, DATE_PROPERTY);
        if (!modelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Model with id " + id + " not found");
        }
        Page<Evaluation> result = evaluationRepository.findByModelId(id, pageable);
        return ListResponse.of(result, EvaluationDto.Response::from, page, limit);
    }

    @GetMapping("/users/{id}/evaluations")
    public ListResponse<EvaluationDto.Response> listByUser(
            @PathVariable("id") UUID id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Pageable pageable = Pagination.of(page, limit, DATE_PROPERTY);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User with id " + id + " not found");
        }
        Page<Evaluation> result = evaluationRepository.findByAuthorId(id, pageable);
        return ListResponse.of(result, EvaluationDto.Response::from, page, limit);
    }

    @PostMapping("/evaluations")
    @Transactional
    public ResponseEntity<EvaluationDto.Response> create(@Valid @RequestBody EvaluationDto.Create dto) {
        checkValueRange(dto.metric(), dto.value());
        User author = userRepository.findById(dto.author())
                .orElseThrow(() -> new BodyNotValidException(
                        "Author with id " + dto.author() + " does not exist"));
        Model model = modelRepository.findById(dto.model())
                .orElseThrow(() -> new BodyNotValidException(
                        "Model with id " + dto.model() + " does not exist"));
        Evaluation saved = evaluationRepository.save(dto.toEntity(author, model));
        return ResponseEntity.status(HttpStatus.CREATED).body(EvaluationDto.Response.from(saved));
    }

    @DeleteMapping("/evaluations/{id}")
    @Transactional
    public IdResponse delete(@PathVariable("id") UUID id) {
        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation with id " + id + " not found"));
        evaluationRepository.delete(evaluation);
        return new IdResponse(id);
    }

    /** accuracy, f1 et auc : de 0 à 1. rmse et mae : positif ou nul. */
    private void checkValueRange(String metric, double value) {
        if (BOUNDED_METRICS.contains(metric)) {
            if (value < 0 || value > 1) {
                throw new BodyNotValidException(
                        "Value for metric '" + metric + "' must be between 0 and 1");
            }
        } else if (value < 0) {
            throw new BodyNotValidException(
                    "Value for metric '" + metric + "' must be greater than or equal to 0");
        }
    }
}