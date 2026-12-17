package com.example.mlregistry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "evaluations")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** accuracy, f1, auc, rmse ou mae (validé dans les DTO). */
    @Column(nullable = false, length = 20)
    private String metric;

    @Column(name = "metric_value", nullable = false)
    private double value;

    @Column(length = 100)
    private String datasetName;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false, updatable = false)
    private Instant publishDate;

    /** Auteur : supprimer le user supprime ses évaluations. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User author;

    /** Modèle évalué : supprimer le modèle supprime ses évaluations. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Model model;

    @PrePersist
    void onCreate() {
        if (publishDate == null) {
            publishDate = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getMetric() { return metric; }
    public void setMetric(String metric) { this.metric = metric; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Instant getPublishDate() { return publishDate; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public Model getModel() { return model; }
    public void setModel(Model model) { this.model = model; }
}