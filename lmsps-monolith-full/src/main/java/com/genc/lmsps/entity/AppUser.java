package com.genc.lmsps.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * A login account in the system.
 * Every person (admin, registrar, instructor, student) has one AppUser row.
 *
 * authorities  — roles like "ROLE_ADMIN", "ROLE_STUDENT", "ROLE_INSTRUCTOR"
 * studentId    — links to the Student record if this account belongs to a student
 * teacherId    — instructor ID (uppercase username) if this is an instructor account
 */
@Entity
@Table(name = "app_users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    @NotBlank
    @Size(max = 80)
    private String username;

    @Column(nullable = false)
    @NotBlank
    private String password;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(nullable = false)
    @NotBlank
    @Size(max = 100)
    private String displayName;

    // Set when this account belongs to a student
    private Long studentId;

    // Set when this account belongs to an instructor
    @Column(unique = true)
    private String teacherId;

    // Roles — stored as separate rows in app_user_authorities table
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "app_user_authorities", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "authority", nullable = false)
    @Builder.Default
    private Set<String> authorities = new HashSet<>();
}

