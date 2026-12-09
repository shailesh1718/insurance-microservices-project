
package com.shailesh.policyservice.repository;

import com.shailesh.policyservice.entity.OutboxEvent;
import com.shailesh.policyservice.enums.OutboxEventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(OutboxEventStatus status);
}
