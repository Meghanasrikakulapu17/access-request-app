package com.vigilstack.accessrequest;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestEventRepository extends JpaRepository<RequestEvent, Long> {
    List<RequestEvent> findByRequestIdOrderByCreatedAtAscIdAsc(Long requestId);
}
