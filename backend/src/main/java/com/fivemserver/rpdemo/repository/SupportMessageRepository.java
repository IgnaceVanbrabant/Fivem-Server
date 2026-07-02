package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.SupportMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportMessageRepository extends JpaRepository<SupportMessage, Long> {

    List<SupportMessage> findByTicket_IdOrderByCreatedAtAsc(Long ticketId);
}
