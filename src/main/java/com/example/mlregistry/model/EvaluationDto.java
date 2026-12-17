package com.example.mlregistry.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/** Les formats JSON d'une évaluation : Evaluation Create et Evaluation. */
public final class EvaluationDto {

    private EvaluationDto() {
    }

    /** Evaluation Create : author, model, metric et value sont obligatoires. */
    public record Create(
            @NotBlank
            @Pattern(regexp = "^(accuracy|f1|auc|rmse|mae)$",
                    message = "metric must be accuracy, f1, auc, rmse or mae")
            String metric,
            @NotNull Double value,
            @Size(min = 2, max = 100) String datasetName,
            @Size(min = 2, max = 500) String comment,
            @NotNull UUID author,
            @NotNull UUID model
    ) {

        /** L'auteur et le modèle sont résolus par le controller (ils doivent exister). */
        public Evaluation toEntity(User authorUser, Model modelEntity) {
            Evaluation evaluation = new Evaluation();
            evaluation.setMetric(metric);
            evaluation.setValue(value);
            evaluation.setDatasetName(datasetName);
            evaluation.setComment(comment);
            evaluation.setAuthor(authorUser);
            evaluation.setModel(modelEntity);
            return evaluation;
        }
    }

    /** Evaluation : author est un User Preview, model est l'id du modèle. */
    public record Response(
            UUID id,
            String metric,
            double value,
            String datasetName,
            String comment,
            UserDto.Preview author,
            UUID model,
            Instant publishDate
    ) {

        public static Response from(Evaluation evaluation) {
            return new Response(evaluation.getId(), evaluation.getMetric(), evaluation.getValue(),
                    evaluation.getDatasetName(), evaluation.getComment(),
                    UserDto.Preview.from(evaluation.getAuthor()),
                    evaluation.getModel().getId(), // l'id d'un proxy LAZY n'initialise pas le modèle
                    evaluation.getPublishDate());
        }
    }
}