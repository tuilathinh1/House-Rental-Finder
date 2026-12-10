package com.university.houserental.repository;

import com.university.houserental.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email, Pageable page);
    Optional<Notification> findByIdAndRecipientEmailIgnoreCase(Long id, String email);
    long countByRecipientEmailIgnoreCaseAndReadFlagFalse(String email);
}
