package com.university.houserental.service;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Notification;
import com.university.houserental.dto.Pagination;
import com.university.houserental.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }

    @Transactional(propagation = Propagation.MANDATORY)
    public void send(Account recipient, String message) {
        notifications.save(new Notification(recipient, message));
    }

    @Transactional(readOnly = true)
    public Page<Notification> mine(String email, int page) {
        Pagination.requireValidPage(page);
        return notifications.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(email, PageRequest.of(page, 20));
    }

    @Transactional(readOnly = true)
    public long unread(String email) {
        return notifications.countByRecipientEmailIgnoreCaseAndReadFlagFalse(email);
    }

    @Transactional
    public void markRead(Long id, String email) {
        notifications.findByIdAndRecipientEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)).markRead();
    }

    @Transactional
    public void markUnread(Long id, String email) {
        notifications.findByIdAndRecipientEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)).markUnread();
    }
}
