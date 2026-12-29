package com.sp.accounts.repository;

import com.sp.accounts.entity.EventMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<EventMessage, Long> {

    public List<EventMessage> findByStatus(String status);
}
