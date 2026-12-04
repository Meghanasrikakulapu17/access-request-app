package com.vigilstack.accessrequest;

import jakarta.persistence.*;
import java.time.Instant;

/** One access request. The current state lives here; the full history lives in RequestEvent. */
@Entity
@Table(name = "access_requests")
public class AccessRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String requesterName;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_system")
    private AccessSystem system;

    private String reason;

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;

    private Instant createdAt = Instant.now();
    private String decidedBy;
    private Instant decidedAt;
    private String rejectionReason;

    public Long getId() { return id; }
    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String v) { this.requesterName = v; }
    public AccessSystem getSystem() { return system; }
    public void setSystem(AccessSystem v) { this.system = v; }
    public String getReason() { return reason; }
    public void setReason(String v) { this.reason = v; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus v) { this.status = v; }
    public Instant getCreatedAt() { return createdAt; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String v) { this.decidedBy = v; }
    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant v) { this.decidedAt = v; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String v) { this.rejectionReason = v; }
}
