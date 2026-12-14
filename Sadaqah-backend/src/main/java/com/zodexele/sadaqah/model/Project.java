package com.zodexele.sadaqah.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "slug", nullable = false, unique = true, length = 140)
    private String slug;

    @Column(name = "category", nullable = false, length = 40)
    private String category;

    @Column(name = "short_description", nullable = false, columnDefinition = "TEXT")
    private String shortDescription;

    @Column(name = "full_description", columnDefinition = "TEXT")
    private String fullDescription;

    @Column(name = "cta_label", length = 50)
    private String ctaLabel;

    @Column(name = "cover_image_url", nullable = false, columnDefinition = "TEXT")
    private String coverImageUrl;

    @Column(name = "preset_amount", precision = 10, scale = 2)
    private BigDecimal presetAmount;

    @Column(name = "preset_label", length = 100)
    private String presetLabel;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "impact_metric_label", length = 100)
    private String impactMetricLabel;

    @Column(name = "impact_count")
    private Integer impactCount;

    @Column(name = "show_impact_stat")
    private Boolean showImpactStat;

    @Column(name = "raised_amount", precision = 12, scale = 2)
    private BigDecimal raisedAmount;

    @Column(name = "is_featured")
    private Boolean isFeatured;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Project() {}

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (ctaLabel == null) ctaLabel = "DONATE NOW";
        if (impactCount == null) impactCount = 0;
        if (showImpactStat == null) showImpactStat = false;
        if (raisedAmount == null) raisedAmount = BigDecimal.ZERO;
        if (isFeatured == null) isFeatured = true;
        if (displayOrder == null) displayOrder = 0;
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (impactCount != null && impactCount > 0) showImpactStat = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }

    public String getFullDescription() { return fullDescription; }
    public void setFullDescription(String fullDescription) { this.fullDescription = fullDescription; }

    public String getCtaLabel() { return ctaLabel; }
    public void setCtaLabel(String ctaLabel) { this.ctaLabel = ctaLabel; }

    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

    public BigDecimal getPresetAmount() { return presetAmount; }
    public void setPresetAmount(BigDecimal presetAmount) { this.presetAmount = presetAmount; }

    public String getPresetLabel() { return presetLabel; }
    public void setPresetLabel(String presetLabel) { this.presetLabel = presetLabel; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public String getImpactMetricLabel() { return impactMetricLabel; }
    public void setImpactMetricLabel(String impactMetricLabel) { this.impactMetricLabel = impactMetricLabel; }

    public Integer getImpactCount() { return impactCount; }
    public void setImpactCount(Integer impactCount) { this.impactCount = impactCount; }

    public Boolean getShowImpactStat() { return showImpactStat; }
    public void setShowImpactStat(Boolean showImpactStat) { this.showImpactStat = showImpactStat; }

    public BigDecimal getRaisedAmount() { return raisedAmount; }
    public void setRaisedAmount(BigDecimal raisedAmount) { this.raisedAmount = raisedAmount; }

    public Boolean getIsFeatured() { return isFeatured; }
    public void setIsFeatured(Boolean isFeatured) { this.isFeatured = isFeatured; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

}
