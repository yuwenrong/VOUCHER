package com.example.coder_voucher.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vouchers")
public class Voucher {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Column(unique = true)
    private String code;
    
    @NotNull
    private String name;
    
    private String description;
    
    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal discountAmount;
    
    @NotNull
    private String discountType; // FIXED, PERCENTAGE
    
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal minimumOrderAmount;
    
    @NotNull
    @Min(1)
    private Integer totalQuantity;
    
    @NotNull
    private Integer claimedQuantity = 0;
    
    @NotNull
    private LocalDateTime startTime;
    
    @NotNull
    private LocalDateTime endTime;
    
    @NotNull
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @Enumerated(EnumType.STRING)
    private VoucherStatus status = VoucherStatus.ACTIVE;
    
    public enum VoucherStatus {
        ACTIVE, INACTIVE, EXPIRED
    }
    
    // Constructors
    public Voucher() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Voucher(String code, String name, String description, BigDecimal discountAmount, 
                  String discountType, BigDecimal minimumOrderAmount, Integer totalQuantity,
                  LocalDateTime startTime, LocalDateTime endTime) {
        this();
        this.code = code;
        this.name = name;
        this.description = description;
        this.discountAmount = discountAmount;
        this.discountType = discountType;
        this.minimumOrderAmount = minimumOrderAmount;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    
    public String getDiscountType() {
        return discountType;
    }
    
    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }
    
    public BigDecimal getMinimumOrderAmount() {
        return minimumOrderAmount;
    }
    
    public void setMinimumOrderAmount(BigDecimal minimumOrderAmount) {
        this.minimumOrderAmount = minimumOrderAmount;
    }
    
    public Integer getTotalQuantity() {
        return totalQuantity;
    }
    
    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
    
    public Integer getClaimedQuantity() {
        return claimedQuantity;
    }
    
    public void setClaimedQuantity(Integer claimedQuantity) {
        this.claimedQuantity = claimedQuantity;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public VoucherStatus getStatus() {
        return status;
    }
    
    public void setStatus(VoucherStatus status) {
        this.status = status;
    }
    
    // Helper methods
    public boolean isAvailable() {
        LocalDateTime now = LocalDateTime.now();
        return status == VoucherStatus.ACTIVE && 
               now.isAfter(startTime) && 
               now.isBefore(endTime) && 
               claimedQuantity < totalQuantity;
    }
    
    public Integer getAvailableQuantity() {
        return totalQuantity - claimedQuantity;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}