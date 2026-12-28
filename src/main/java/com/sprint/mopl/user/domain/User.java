package com.sprint.mopl.user.domain;

import com.sprint.mopl.global.common.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseUpdatableEntity {

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 20)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String passwordHash;

    @Column(columnDefinition = "TEXT")
    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(10)")
    private UserRole role;

    @Column(name = "is_locked", nullable = false)
    private boolean locked;

    private User(String email, String name, String passwordHash, UserRole role) {
        this.email = normalizeEmail(email);
        this.name = name;
        this.passwordHash = passwordHash;
        this.role = role;
        this.locked = false;
    }

    public static User create(String email, String name, String passwordHash) {
        return new User(email, name, passwordHash, UserRole.USER);
    }

    public static User createAdmin(String email, String name, String passwordHash) {
        return new User(email, name, passwordHash, UserRole.ADMIN);
    }

    public static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
