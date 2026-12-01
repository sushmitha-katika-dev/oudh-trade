package com.oudhtrade.entity;

import com.oudhtrade.enums.DocumentRequirement;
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
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "checklist_documents")
public class ChecklistDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "checklist_version_id", nullable = false)
    private ChecklistVersion checklistVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_type_id", nullable = false)
    private DocumentType documentType;

    @Column(name = "document_name", nullable = false, length = 180)
    private String documentName;

    @Column(name = "document_type_label", nullable = false, length = 120)
    private String documentTypeLabel;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DocumentRequirement requirement = DocumentRequirement.REQUIRED;

    @Column(nullable = false)
    private boolean required = true;

    @Column(name = "accepted_formats", nullable = false, length = 120)
    private String acceptedFormats = "PDF,JPG,PNG";

    @Column(name = "max_file_size_mb", nullable = false)
    private int maxFileSizeMb = 10;

    @Column(name = "expiry_required", nullable = false)
    private boolean expiryRequired = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicable_country_id")
    private Country applicableCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicable_role_id")
    private Role applicableRole;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 1;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public ChecklistVersion getChecklistVersion() { return checklistVersion; }
    public void setChecklistVersion(ChecklistVersion checklistVersion) { this.checklistVersion = checklistVersion; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }
    public String getDocumentTypeLabel() { return documentTypeLabel; }
    public void setDocumentTypeLabel(String documentTypeLabel) { this.documentTypeLabel = documentTypeLabel; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public DocumentRequirement getRequirement() { return requirement; }
    public void setRequirement(DocumentRequirement requirement) {
        this.requirement = requirement;
        this.required = requirement == DocumentRequirement.REQUIRED;
    }
    public boolean isRequired() { return required; }
    public void setRequired(boolean required) {
        this.required = required;
        this.requirement = required ? DocumentRequirement.REQUIRED : DocumentRequirement.OPTIONAL;
    }
    public String getAcceptedFormats() { return acceptedFormats; }
    public void setAcceptedFormats(String acceptedFormats) { this.acceptedFormats = acceptedFormats; }
    public int getMaxFileSizeMb() { return maxFileSizeMb; }
    public void setMaxFileSizeMb(int maxFileSizeMb) { this.maxFileSizeMb = maxFileSizeMb; }
    public boolean isExpiryRequired() { return expiryRequired; }
    public void setExpiryRequired(boolean expiryRequired) { this.expiryRequired = expiryRequired; }
    public Country getApplicableCountry() { return applicableCountry; }
    public void setApplicableCountry(Country applicableCountry) { this.applicableCountry = applicableCountry; }
    public Role getApplicableRole() { return applicableRole; }
    public void setApplicableRole(Role applicableRole) { this.applicableRole = applicableRole; }
    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
}
