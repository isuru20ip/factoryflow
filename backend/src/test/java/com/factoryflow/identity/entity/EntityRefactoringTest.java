package com.factoryflow.identity.entity;

import com.factoryflow.identity.entity.enums.RoleName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EntityRefactoringTest {

    @Test
    void testRoleLombokBuilderAndGetters() {
        Role role = Role.builder()
                .id(1)
                .name(RoleName.OWNER)
                .description("Owner role")
                .build();

        assertThat(role.getId()).isEqualTo(1);
        assertThat(role.getName()).isEqualTo(RoleName.OWNER);
        assertThat(role.getDescription()).isEqualTo("Owner role");
        assertThat(role.toString()).contains("OWNER", "Owner role");
    }

    @Test
    void testRoleConvenienceConstructor() {
        Role role = new Role(RoleName.MANAGER, "Manager role");
        assertThat(role.getName()).isEqualTo(RoleName.MANAGER);
        assertThat(role.getDescription()).isEqualTo("Manager role");
    }

    @Test
    void testUserLombokBuilderAndLifecycle() {
        UUID id = UUID.randomUUID();
        User user = User.builder()
                .id(id)
                .username("testuser")
                .email("test@example.com")
                .passwordHash("secretHash")
                .build();

        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getUsername()).isEqualTo("testuser");
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPasswordHash()).isEqualTo("secretHash");
        assertThat(user.isActive()).isTrue();
        assertThat(user.getRoles()).isEmpty();

        // Verify toString excludes passwordHash
        assertThat(user.toString()).doesNotContain("secretHash");
    }

    @Test
    void testUserCreateFactoryMethodAndRoles() {
        User user = User.create("factory_user", "user@factory.com", "hashed_pw");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("factory_user");
        assertThat(user.getEmail()).isEqualTo("user@factory.com");
        assertThat(user.isActive()).isTrue();
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();

        Role role = new Role(RoleName.WAREHOUSE, "Warehouse staff");
        user.addRole(role);
        assertThat(user.getRoles()).containsExactly(role);

        user.removeRole(role);
        assertThat(user.getRoles()).isEmpty();
    }
}
