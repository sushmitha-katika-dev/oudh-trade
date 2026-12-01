package com.oudhtrade.entity;

import com.oudhtrade.enums.ChecklistStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "checklists")
public class Checklist {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id")
    private Region region;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "condition_id")
    private BusinessConditionEntity condition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ChecklistStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_published_version_id")
    private ChecklistVersion currentPublishedVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "active_draft_version_id")
    private ChecklistVersion activeDraftVersion;

    @Column(name = "open_cases_on_older_versions", nullable = false)
    private int openCasesOnOlderVersions = 0;

    @Column(nullable = false)
    private boolean deleted = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Region getRegion() { return region; }
    public void setRegion(Region region) { this.region = region; }
    public BusinessConditionEntity getCondition() { return condition; }
    public void setCondition(BusinessConditionEntity condition) { this.condition = condition; }
    public ChecklistStatus getStatus() { return status; }
    public void setStatus(ChecklistStatus status) { this.status = status; }
    public ChecklistVersion getCurrentPublishedVersion() { return currentPublishedVersion; }
    public void setCurrentPublishedVersion(ChecklistVersion currentPublishedVersion) { this.currentPublishedVersion = currentPublishedVersion; }
    public ChecklistVersion getActiveDraftVersion() { return activeDraftVersion; }
    public void setActiveDraftVersion(ChecklistVersion activeDraftVersion) { this.activeDraftVersion = activeDraftVersion; }
    public int getOpenCasesOnOlderVersions() { return openCasesOnOlderVersions; }
    public void setOpenCasesOnOlderVersions(int openCasesOnOlderVersions) { this.openCasesOnOlderVersions = openCasesOnOlderVersions; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
