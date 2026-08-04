package com.vldr2212.twofactorauth.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Пользователь идентифицированный по email или phone
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_sequence", allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true)
    private  String authIdentifier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IdentifierType identifierType;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    public User(String authIdentifier, IdentifierType identifierType) {
        this.authIdentifier = authIdentifier;
        this.identifierType = identifierType;
    }

}