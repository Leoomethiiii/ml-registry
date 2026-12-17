package com.example.mlregistry.controller;

import com.example.mlregistry.dao.UserRepository;
import com.example.mlregistry.exception.BodyNotValidException;
import com.example.mlregistry.exception.ResourceNotFoundException;
import com.example.mlregistry.model.IdResponse;
import com.example.mlregistry.model.ListResponse;
import com.example.mlregistry.model.User;
import com.example.mlregistry.model.UserDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Liste paginée, triée par date d'inscription (la plus récente d'abord). */
    @GetMapping
    public ListResponse<UserDto.Preview> list(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        Page<User> result = userRepository.findAll(Pagination.of(page, limit, "registerDate"));
        return ListResponse.of(result, UserDto.Preview::from, page, limit);
    }

    @GetMapping("/{id}")
    public UserDto.Full get(@PathVariable("id") UUID id) {
        return UserDto.Full.from(findOrThrow(id));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<UserDto.Full> create(@Valid @RequestBody UserDto.Create dto) {
        User user = dto.toEntity();
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new BodyNotValidException("A user with this email already exists");
        }
        User saved = userRepository.save(user);
        return ResponseEntity.created(URI.create("/api/users/" + saved.getId()))
                .body(UserDto.Full.from(saved));
    }

    /** Mise à jour partielle. L'email ne peut pas être modifié. */
    @PatchMapping("/{id}")
    @Transactional
    public UserDto.Full update(@PathVariable("id") UUID id, @Valid @RequestBody UserDto.Update dto) {
        User user = findOrThrow(id);
        if (dto.email() != null) {
            throw new BodyNotValidException("The email of a user cannot be modified");
        }
        dto.applyTo(user);
        // L'entité est gérée par JPA : les changements sont enregistrés au commit
        return UserDto.Full.from(user);
    }

    /**
     * Les modèles et évaluations de l'utilisateur sont supprimés par la base
     * (ON DELETE CASCADE, défini sur les entités avec @OnDelete).
     */
    @DeleteMapping("/{id}")
    @Transactional
    public IdResponse delete(@PathVariable("id") UUID id) {
        userRepository.delete(findOrThrow(id));
        return new IdResponse(id);
    }

    private User findOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));
    }
}