package com.example.coder_voucher.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_vouchers")
public class UserVoucher {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id", nullable = false)
    private Voucher voucher;
    
    @NotNull
    private LocalDateTime claimedAt;
    
    private LocalDateTime usedAt;
    
    private LocalDateTime rollbackAt;
    
    @Enumerated(EnumType.STRING)
    private ClaimStatus status = ClaimStatus.CLAIMED;
    
    public enum ClaimStatus {
        CLAIMED, USED, EXPIRED, ROLLBACK
    }
    
    // Constructors
    public UserVoucher() {
        this.claimedAt = LocalDateTime.now();
    }
    
    public UserVoucher(User user, Voucher voucher) {
        this();
        this.user = user;
        this.voucher = voucher;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Voucher getVoucher() {
        return voucher;
    }
    
    public void setVoucher(Voucher voucher) {
        this.voucher = voucher;
    }
    
    public LocalDateTime getClaimedAt() {
        return claimedAt;
    }
    
    public void setClaimedAt(LocalDateTime claimedAt) {
        this.claimedAt = claimedAt;
    }
    
    public LocalDateTime getUsedAt() {
        return usedAt;
    }
    
    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }
    
    public LocalDateTime getRollbackAt() {
        return rollbackAt;
    }
    
    public void setRollbackAt(LocalDateTime rollbackAt) {
        this.rollbackAt = rollbackAt;
    }
    
    public ClaimStatus getStatus() {
        return status;
    }
    
    public void setStatus(ClaimStatus status) {
        this.status = status;
    }
    
    // Helper methods
    public boolean canBeRolledBack() {
        return status == ClaimStatus.CLAIMED && usedAt == null;
    }
    
    public void rollback() {
        if (canBeRolledBack()) {
            this.status = ClaimStatus.ROLLBACK;
            this.rollbackAt = LocalDateTime.now();
        }
    }
    
    public void markAsUsed() {
        if (status == ClaimStatus.CLAIMED) {
            this.status = ClaimStatus.USED;
            this.usedAt = LocalDateTime.now();
        }
    }
}