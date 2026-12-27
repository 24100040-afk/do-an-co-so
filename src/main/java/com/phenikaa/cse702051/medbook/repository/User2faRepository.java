package com.phenikaa.cse702051.medbook.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.phenikaa.cse702051.medbook.model.User2fa;

public interface User2faRepository extends JpaRepository<User2fa, Long> {

    Optional<User2fa> findByUserId(Long userId);

    boolean existsByUserIdAndEnabledTrue(Long userId);
}
