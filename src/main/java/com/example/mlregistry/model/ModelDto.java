package com.example.mlregistry.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Les formats JSON d'un modèle : Model Preview, Model (complet), création et mise à jour. */
public final class ModelDto {

    private static final int PREVIEW_LENGTH = 50;

    private ModelDto() {
    }

    /** Model Preview : modèle inclus dans une liste (description tronquée à 50 caractères). */
    public record Preview(
            UUID id,
            String name,
            String description,
            String framework,
            String version,
            long downloads,
            List<String> tags,
            Instant publishDate,
            UserDto.Preview owner
    ) {

        public static Preview from(Model model) {
            return new Preview(model.getId(), model.getName(), truncate(model.getDescription()),
                    model.getFramework(), model.getVersion(), model.getDownloads(),
                    sortedTags(model), model.getPublishDate(),
                    UserDto.Preview.from(model.getOwner()));
        }
    }

    /** Model : données complètes, retournées par l'id. */
    public record Full(
            UUID id,
            String name,
            String description,
            String framework,
            String version,
            String artifactUrl,
            long downloads,
            List<String> tags,
            Instant publishDate,
            UserDto.Preview owner
    ) {

        public static Full from(Model model) {
            return new Full(model.getId(), model.getName(), model.getDescription(),
                    model.getFramework(), model.getVersion(), model.getArtifactUrl(),
                    model.getDownloads(), sortedTags(model), model.getPublishDate(),
                    UserDto.Preview.from(model.getOwner()));
        }
    }

    /** Model Create : corps de POST /api/models. owner, name, framework et version sont obligatoires. */
    public record Create(
            @NotBlank @Size(min = 3, max = 50) String name,
            @Size(min = 6, max = 1000) String description,
            @NotBlank
            @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$",
                    message = "framework must be pytorch, tensorflow, sklearn, xgboost or other")
            String framework,
            @NotBlank @Size(max = 50) String version,
            @URL @Size(min = 6, max = 200) String artifactUrl,
            @PositiveOrZero Long downloads,
            List<@NotBlank @Size(max = 50) String> tags,
            @NotNull UUID owner
    ) {

        /** Le propriétaire est résolu par le controller (il doit exister). */
        public Model toEntity(User ownerUser) {
            Model model = new Model();
            model.setName(name);
            model.setDescription(description);
            model.setFramework(framework);
            model.setVersion(version);
            model.setArtifactUrl(artifactUrl);
            model.setDownloads(downloads == null ? 0 : downloads);
            model.setTags(normalizeTags(tags));
            model.setOwner(ownerUser);
            return model;
        }
    }

    /** Corps de PATCH /api/models/{id}. Tout est optionnel ; owner n'est là que pour être refusé. */
    public record Update(
            @Size(min = 3, max = 50) String name,
            @Size(min = 6, max = 1000) String description,
            @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$",
                    message = "framework must be pytorch, tensorflow, sklearn, xgboost or other")
            String framework,
            @Size(min = 1, max = 50) String version,
            @URL @Size(min = 6, max = 200) String artifactUrl,
            @PositiveOrZero Long downloads,
            List<@NotBlank @Size(max = 50) String> tags,
            UUID owner // interdit : refusé par le controller si non null
    ) {

        /** Applique uniquement les champs présents. Les tags fournis remplacent la liste entière. */
        public void applyTo(Model model) {
            if (name != null) model.setName(name);
            if (description != null) model.setDescription(description);
            if (framework != null) model.setFramework(framework);
            if (version != null) model.setVersion(version);
            if (artifactUrl != null) model.setArtifactUrl(artifactUrl);
            if (downloads != null) model.setDownloads(downloads);
            if (tags != null) {
                model.getTags().clear();
                model.getTags().addAll(normalizeTags(tags));
            }
        }
    }

    private static String truncate(String description) {
        if (description == null || description.length() <= PREVIEW_LENGTH) {
            return description;
        }
        return description.substring(0, PREVIEW_LENGTH);
    }

    private static List<String> sortedTags(Model model) {
        return model.getTags().stream().sorted().toList();
    }

    /** Tags nettoyés : espaces retirés, minuscules, sans doublon ni valeur vide. */
    private static Set<String> normalizeTags(Collection<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.isBlank()) {
                    result.add(tag.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return result;
    }
}