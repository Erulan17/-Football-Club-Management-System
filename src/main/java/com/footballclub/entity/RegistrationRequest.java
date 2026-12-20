package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * A request sent by a visitor who wants to be registered as a player.
 * State machine: PENDING -> APPROVED or PENDING -> REJECTED (no way back).
 */
@Entity
@Table(name = "registration_requests")
public class RegistrationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "age", nullable = false)
    private int age;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // stored as VARCHAR (matches schema.sql), not a native ENUM type
    @Column(name = "position", nullable = false, length = 20)
    private PlayerPosition position;

    @Column(name = "email", nullable = false, length = 120)
    private String email;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "message", length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // stored as VARCHAR (matches schema.sql), not a native ENUM type
    @Column(name = "status", nullable = false, length = 20)
    private RegistrationStatus status = RegistrationStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "admin_note", length = 255)
    private String adminNote;

    /** The player created when the request was approved. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_player_id")
    private FootballPlayer createdPlayer;

    protected RegistrationRequest() {
    }

    public RegistrationRequest(String fullName, int age, PlayerPosition position,
                               String email, String phone, String message) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessValidationException("Full name is required");
        }
        if (position == null) {
            throw new BusinessValidationException("Position is required");
        }
        this.fullName = fullName.trim();
        this.age = age;
        this.position = position;
        this.email = email.trim().toLowerCase();
        this.phone = phone.trim();
        this.message = (message == null || message.isBlank()) ? null : message.trim();
    }

    /** JPA life-cycle callback: runs automatically right before the INSERT. */
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void approve(FootballPlayer player, String note) {
        ensurePending();
        this.status = RegistrationStatus.APPROVED;
        this.createdPlayer = player;
        this.adminNote = note;
        this.reviewedAt = LocalDateTime.now();
    }

    public void reject(String note) {
        ensurePending();
        this.status = RegistrationStatus.REJECTED;
        this.adminNote = note;
        this.reviewedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return status == RegistrationStatus.PENDING;
    }

    /** Throws BusinessValidationException if the request was already approved or rejected. */
    public void ensurePending() {
        if (!isPending()) {
            throw new BusinessValidationException(
                    "Request #" + id + " was already " + status.getDisplayName().toLowerCase());
        }
    }

    /** Removes the link to a player that is being deleted (keeps the request as history). */
    public void forgetCreatedPlayer() {
        this.createdPlayer = null;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAge() {
        return age;
    }

    public PlayerPosition getPosition() {
        return position;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMessage() {
        return message;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public FootballPlayer getCreatedPlayer() {
        return createdPlayer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegistrationRequest other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return RegistrationRequest.class.hashCode();
    }

    @Override
    public String toString() {
        return "RegistrationRequest{id=" + id + ", name='" + fullName + "', position=" + position
                + ", status=" + status + "}";
    }
}
