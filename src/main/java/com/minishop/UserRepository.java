package com.minishop;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

    User findByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    User findByEmailIgnoreCase(String email);
}
