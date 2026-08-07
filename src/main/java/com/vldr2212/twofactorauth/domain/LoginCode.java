package com.vldr2212.twofactorauth.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Одноразовый код для логина
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "login_codes")
public class LoginCode {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "login_codes_seq")
    @SequenceGenerator(name = "login_codes_seq", sequenceName = "login_codes_sequence", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String codeHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoginCodeStatus status;

    @Column(nullable = false)
    private int attemptsCallCount;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    @UpdateTimestamp
    @Column
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private  User user;

    public LoginCode(User user, String codeHash, LocalDateTime expiresAt) {
        this.user = user;
        this.codeHash = codeHash;
        this.status = LoginCodeStatus.ACTIVE;
        this.attemptsCallCount = 0;
        this.expiresAt = expiresAt;
    }

}