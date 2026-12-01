package com.oudhtrade.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    @JoinColumn(name = "checklist_id", nullable = false)
    private Checklist checklist;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    protected ChecklistDocument() {
    }

    public ChecklistDocument(Checklist checklist, String name, int displayOrder) {
        this.checklist = checklist;
        this.name = name;
        this.displayOrder = displayOrder;
    }

    public UUID getId() { return id; }
    public Checklist getChecklist() { return checklist; }
    public String getName() { return name; }
    public int getDisplayOrder() { return displayOrder; }
}
