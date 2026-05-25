package com.dev.rggt.kanban.domain.user;

import com.dev.rggt.kanban.domain.board.Board;
import com.dev.rggt.kanban.domain.task.Task;
import com.dev.rggt.kanban.domain.user.dto.CreateUserDTO;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity(name = "Usuario")
@Table(name = "users")
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private String password;

    @OneToMany(mappedBy = "owner")
    private List<Board> boards;

    @OneToMany(mappedBy = "assignedUser")
    private List<Task> tasks;

    public Usuario(CreateUserDTO datos, String passwordCodificada) {
        this.username = datos.username();
        this.password = passwordCodificada;
        this.email = datos.email();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
