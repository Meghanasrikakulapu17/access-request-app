package com.vigilstack.accessrequest;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** All business rules live here, so the controller stays thin and the rules are easy to test. */
@Service
public class AccessRequestService {
    private final AccessRequestRepository requests;
    private final RequestEventRepository events;

    public AccessRequestService(AccessRequestRepository requests, RequestEventRepository events) {
        this.requests = requests;
        this.events = events;
    }

    @Transactional
    public AccessRequest create(CreateRequestDto dto) {
        AccessRequest r = new AccessRequest();
        r.setRequesterName(dto.requesterName().trim());
        r.setSystem(dto.system());
        r.setReason(dto.reason().trim());
        r = requests.save(r);
        events.save(new RequestEvent(r.getId(), EventAction.CREATED, r.getRequesterName(), r.getReason()));
        return r;
    }

    public List<AccessRequest> list() {
        return requests.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public AccessRequest approve(Long id, String manager) {
        AccessRequest r = findPending(id);
        r.setStatus(RequestStatus.APPROVED);
        r.setDecidedBy(manager.trim());
        r.setDecidedAt(Instant.now());
        events.save(new RequestEvent(id, EventAction.APPROVED, r.getDecidedBy(), null));
        return r;
    }

    @Transactional
    public AccessRequest reject(Long id, String manager, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A reason is required when rejecting a request");
        }
        AccessRequest r = findPending(id);
        r.setStatus(RequestStatus.REJECTED);
        r.setDecidedBy(manager.trim());
        r.setDecidedAt(Instant.now());
        r.setRejectionReason(reason.trim());
        events.save(new RequestEvent(id, EventAction.REJECTED, r.getDecidedBy(), r.getRejectionReason()));
        return r;
    }

    public List<RequestEvent> history(Long id) {
        if (!requests.existsById(id)) {
            throw new NoSuchElementException("Request " + id + " not found");
        }
        return events.findByRequestIdOrderByCreatedAtAscIdAsc(id);
    }

    private AccessRequest findPending(Long id) {
        AccessRequest r = requests.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Request " + id + " not found"));
        if (r.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request " + id + " is already " + r.getStatus());
        }
        return r;
    }
}
