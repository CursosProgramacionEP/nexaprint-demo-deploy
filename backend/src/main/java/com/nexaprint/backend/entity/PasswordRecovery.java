package com.nexaprint.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "password_recovery", indexes = @Index(name = "idx_password_recovery_hash", columnList = "code_hash"))
@Getter @Setter @NoArgsConstructor
public class PasswordRecovery {
    @Id @Column(length = 254)
    private String email;
    @Column(name = "code_hash", length = 100)
    private String codeHash;
    private Instant expiresAt;
    private Instant lastSentAt;
    private int attempts;
    @Column(nullable = false)
    private long sessionVersion;

    public PasswordRecovery(String email) { this.email = email; }
}
