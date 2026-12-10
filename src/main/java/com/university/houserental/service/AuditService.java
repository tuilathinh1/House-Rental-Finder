package com.university.houserental.service;

import com.university.houserental.entity.AuditEvent;
import com.university.houserental.dto.Pagination;
import com.university.houserental.repository.AuditEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditEventRepository events;
    public AuditService(AuditEventRepository events) { this.events = events; }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String actor, String action, String resourceType, Long resourceId) {
        events.save(new AuditEvent(actor, action, resourceType, resourceId));
    }

    @Transactional(readOnly = true)
    public Page<AuditEvent> recent(int page) {
        Pagination.requireValidPage(page);
        return events.findAllByOrderByCreatedAtDesc(PageRequest.of(page, 20));
    }
}
