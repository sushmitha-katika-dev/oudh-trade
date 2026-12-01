package com.oudhtrade.admin.entity;

import com.oudhtrade.admin.enums.ChecklistStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "checklists")
public class Checklist extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 160)
    private String country;

    @Column(name = "role_name", nullable = false, length = 100)
    private String role;

    @Column(name = "role_category", nullable = false, length = 80)
    private String roleCategory;

    @Column(name = "condition_name", nullable = false, length = 160)
    private String conditionName;

    @Column(nullable = false, length = 100)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChecklistStatus status;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "published_version")
    private Integer publishedVersion;

    @Column(name = "last_published")
    private Instant lastPublished;

    @Column(name = "open_cases", nullable = false, length = 160)
    private String openCases;

    @Column(name = "has_draft", nullable = false)
    private boolean hasDraft;

    @Column(nullable = false)
    private boolean submitted;

    @Version
    @Column(name = "lock_version", nullable = false)
    private long lockVersion;

    @OneToMany(mappedBy = "checklist", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private Set<ChecklistDocument> documents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "checklist", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private Set<DraftDocument> draftDocuments = new LinkedHashSet<>();

    public UUID getId() { return id; }
    public String getCountry() { return country; }
    public String getRole() { return role; }
    public String getRoleCategory() { return roleCategory; }
    public String getConditionName() { return conditionName; }
    public String getRegion() { return region; }
    public ChecklistStatus getStatus() { return status; }
    public void setStatus(ChecklistStatus status) { this.status = status; }
    public int getVersionNumber() { return versionNumber; }
    public void setVersionNumber(int versionNumber) { this.versionNumber = versionNumber; }
    public Integer getPublishedVersion() { return publishedVersion; }
    public void setPublishedVersion(Integer publishedVersion) { this.publishedVersion = publishedVersion; }
    public Instant getLastPublished() { return lastPublished; }
    public void setLastPublished(Instant lastPublished) { this.lastPublished = lastPublished; }
    public String getOpenCases() { return openCases; }
    public void setOpenCases(String openCases) { this.openCases = openCases; }
    public boolean isHasDraft() { return hasDraft; }
    public void setHasDraft(boolean hasDraft) { this.hasDraft = hasDraft; }
    public boolean isSubmitted() { return submitted; }
    public void setSubmitted(boolean submitted) { this.submitted = submitted; }
    public long getLockVersion() { return lockVersion; }
    public Set<ChecklistDocument> getDocuments() { return documents; }
    public Set<DraftDocument> getDraftDocuments() { return draftDocuments; }
}
