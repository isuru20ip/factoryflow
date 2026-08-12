package com.factoryflow.identity.bootstrap;

import com.factoryflow.identity.entity.Role;
import com.factoryflow.identity.entity.enums.RoleName;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.repository.RoleRepository;
import com.factoryflow.identity.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class UserSeeder implements ApplicationRunner {

    private static final String DEFAULT_PASSWORD = "FactoryFlow123!";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserSeeder(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createUser("owner", "owner@factoryflow.local", RoleName.OWNER);
        createUser("manager", "manager@factoryflow.local", RoleName.MANAGER);
        createUser("warehouse", "warehouse@factoryflow.local", RoleName.WAREHOUSE);
        createUser("delivery", "delivery@factoryflow.local", RoleName.DELIVERY);
        createUser("buyer1", "buyer1@factoryflow.local", RoleName.BUYER_LOCAL);
        createUser("buyer2", "buyer2@factoryflow.local", RoleName.BUYER_OVERSEAS);
    }

    private void createUser(String username, String email, RoleName roleName) {
        if (userRepository.existsByUsername(username)) {
            return;
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));

        User user = User.create(
                username,
                email,
                passwordEncoder.encode(DEFAULT_PASSWORD)
        );

        user.addRole(role);

        userRepository.save(user);
    }
}
