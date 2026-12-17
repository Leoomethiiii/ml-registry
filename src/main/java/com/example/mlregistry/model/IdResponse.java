package com.example.mlregistry.model;

import java.util.UUID;

/** Réponse des suppressions : le sujet demande de retourner l'id. */
public record IdResponse(UUID id) {
}
