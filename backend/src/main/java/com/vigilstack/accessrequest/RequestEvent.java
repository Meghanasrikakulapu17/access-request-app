package com.vigilstack.accessrequest;

import jakarta.persistence.*;
import java.time.Instant;

/** One line of the audit trail: who did what to which request, and when. Never edited or deleted. */
@Entity
@Table(name = "request_events")
public class RequestEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long requestId;

    @Enumerated(EnumType.STRING)
    private EventAction action;

    private String actor;
    private Instant createdAt = Instant.now();
    private String note;

    protected RequestEvent() { }

    public RequestEvent(Long requestId, EventAction action, String actor, String note) {
        this.requestId = requestId;
        this.action = action;
        this.actor = actor;
        this.note = note;
    }

    public Long getId() { return id; }
    public Long getRequestId() { return requestId; }
    public EventAction getAction() { return action; }
    public String getActor() { return actor; }
    public Instant getCreatedAt() { return createdAt; }
    public String getNote() { return note; }
}
