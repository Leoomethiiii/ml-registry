package com.example.mlregistry.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "models")
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 1000)
    private String description;

    /** pytorch, tensorflow, sklearn, xgboost ou other (validé dans les DTO). */
    @Column(nullable = false, length = 20)
    private String framework;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(length = 200)
    private String artifactUrl;

    @Column(nullable = false)
    private long downloads = 0;

    @Column(nullable = false, updatable = false)
    private Instant publishDate;

    /** Propriétaire : obligatoire et non modifiable. Supprimer le user supprime ses modèles. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User owner;

    /** Tags du modèle, table model_tags. Supprimer le modèle supprime ses tags. */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "model_tags", joinColumns = @JoinColumn(name = "model_id"))
    @Column(name = "tag", nullable = false, length = 50)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @BatchSize(size = 50)
    private Set<String> tags = new LinkedHashSet<>();

    @PrePersist
    void onCreate() {
        if (publishDate == null) {
            publishDate = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getArtifactUrl() { return artifactUrl; }
    public void setArtifactUrl(String artifactUrl) { this.artifactUrl = artifactUrl; }
    public long getDownloads() { return downloads; }
    public void setDownloads(long downloads) { this.downloads = downloads; }
    public Instant getPublishDate() { return publishDate; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
}