package com.vigilstack.accessrequest;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST API. There is no login: the frontend sends the chosen role in the X-Role header
 * ("EMPLOYEE" or "MANAGER"). Only MANAGER may approve or reject.
 */
@RestController
@RequestMapping("/api/requests")
public class AccessRequestController {
    private final AccessRequestService service;

    public AccessRequestController(AccessRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccessRequest create(@Valid @RequestBody CreateRequestDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<AccessRequest> list() {
        return service.list();
    }

    @PostMapping("/{id}/approve")
    public AccessRequest approve(@PathVariable Long id,
                                 @RequestHeader(value = "X-Role", defaultValue = "EMPLOYEE") String role,
                                 @Valid @RequestBody DecisionDto dto) {
        requireManager(role);
        return service.approve(id, dto.managerName());
    }

    @PostMapping("/{id}/reject")
    public AccessRequest reject(@PathVariable Long id,
                                @RequestHeader(value = "X-Role", defaultValue = "EMPLOYEE") String role,
                                @Valid @RequestBody DecisionDto dto) {
        requireManager(role);
        return service.reject(id, dto.managerName(), dto.reason());
    }

    @GetMapping("/{id}/history")
    public List<RequestEvent> history(@PathVariable Long id) {
        return service.history(id);
    }

    private void requireManager(String role) {
        if (!"MANAGER".equalsIgnoreCase(role)) {
            throw new ForbiddenException("Only a manager can approve or reject requests");
        }
    }
}
