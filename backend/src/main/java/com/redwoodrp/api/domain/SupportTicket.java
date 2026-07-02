package com.redwoodrp.api.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "support_tickets")
public class SupportTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String status = "open";

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupportMessage> messages = new ArrayList<>();

    protected SupportTicket() {
    }

    public SupportTicket(AppUser user, String subject) {
        this.user = user;
        this.subject = subject;
    }

    public UUID getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public String getSubject() {
        return subject;
    }

    public String getStatus() {
        return status;
    }

    public List<SupportMessage> getMessages() {
        return messages;
    }

    public void addMessage(SupportMessage message) {
        messages.add(message);
        message.setTicket(this);
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
