package com.restaurant.system.entity;

import com.restaurant.system.enums.roles.RoleUser;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Entity
@Table(name = "user_tbl")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Setter
@Getter
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "profile_picture_url", length = 2048)
    private String profilePictureUrl;

    @Column(name = "profile_picture_public_id")
    private String profilePicturePublicId;

    @Column(nullable = false)
    private String password;

    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "provider_id", unique = true)
    private String providerId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<RolesEntity> roles = new HashSet<>();

    public String getName() {
        return this.username;
    }

    public void setName(String name) {
        this.username = name;
    }

    private RoleUser getRoleName(RolesEntity role) {
        return role == null ? null : role.getName();
    }

    public String getRole() {
        if (roles == null || roles.isEmpty()) {
            return RoleUser.PUBLIC_USER.name();
        }
        Set<RoleUser> names = roles.stream()
                .filter(java.util.Objects::nonNull)
                .map(this::getRoleName)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        if (names.contains(RoleUser.ADMIN)) return RoleUser.ADMIN.name();
        if (names.contains(RoleUser.KITCHEN_STAFF)) return RoleUser.KITCHEN_STAFF.name();
        if (names.contains(RoleUser.CASHIER)) return RoleUser.CASHIER.name();
        if (names.contains(RoleUser.WAITER)) return RoleUser.WAITER.name();

        return RoleUser.PUBLIC_USER.name();
    }

    public void setRole(String role) {
        this.roles = new HashSet<>();
        if (role == null || role.isBlank()) {
            return;
        }

        RoleUser normalizedRole = RoleUser.valueOf(role.trim().toUpperCase());
        this.roles.add(new RolesEntity(normalizedRole));
    }

    @Builder.Default
    @OneToMany(mappedBy = "submitted_by")
    private List<OrderEntity> orders = new ArrayList<>();

    public LocalDateTime getCreateAt() {
        return this.createdAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createdAt = createAt;
    }

    public LocalDateTime getUpdateAt() {
        return this.updatedAt;
    }

    public void setUpdateAt(LocalDateTime updateAt) {
        this.updatedAt = updateAt;
    }


}
