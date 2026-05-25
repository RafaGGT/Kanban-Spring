package com.dev.rggt.kanban.domain.user.repository;

import com.dev.rggt.kanban.domain.user.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserRepository extends JpaRepository<Usuario, Long> {
    UserDetails findByUsername(String username);
    UserDetails findByEmail(String email);
}