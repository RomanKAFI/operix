package com.operix.operixbackend.web;

import com.operix.operixbackend.user.Role;
import com.operix.operixbackend.user.User;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private Set<String> roles;

    public static UserResponse fromEntity(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                roleNames
        );
    }
}
