package com.scaler.userservice.repositories;

import com.scaler.userservice.models.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepositories extends JpaRepository<Session, Long> {
    Session save(Session session);
    Session findByToken(String token);
}
