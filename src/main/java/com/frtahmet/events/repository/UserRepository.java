package com.frtahmet.events.repository;

import com.frtahmet.events.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
