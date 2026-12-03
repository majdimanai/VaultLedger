package org.example.bankproject.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.bankproject.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "users")
@Getter
@Setter
public class User implements UserDetails {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private int id;
@Column(nullable = false)
private String first_name;
@Column(nullable = false)
private String last_name;
@Column(unique = true ,nullable = false)
private String email;
@Column(nullable = false)
   private String password;

@Enumerated(EnumType.STRING)
        @Column(nullable = false)
    private Role role;
@Builder.Default
  private  boolean enabled =false;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @OneToOne(mappedBy = "user",cascade =CascadeType.ALL ,fetch = FetchType.LAZY)
    private Wallets wallet;
}
