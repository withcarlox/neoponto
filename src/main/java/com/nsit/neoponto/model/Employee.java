package com.nsit.neoponto.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Data
@Table(name = "employee")
public class Employee implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "registration", nullable = false, unique = true)
    private String registration;

    @Column(unique = true)
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "default_password", nullable = false)
    private boolean defaultPassword;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; // OK


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (this.role == null){
            return Collections.emptyList();
        }
        return List.of(new SimpleGrantedAuthority(this.role.name()));
    }

    @Override
    public String getPassword(){
        return this.password;
    }

    @Override
    public String getUsername(){
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired(){
        return true;
    }

    @Override
    public boolean isAccountNonLocked(){
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired(){
        return true;
    }

    @Override
    public boolean isEnabled(){
        return true;
    }
}