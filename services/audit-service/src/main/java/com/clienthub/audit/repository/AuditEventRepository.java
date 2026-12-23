package com.clienthub.audit.repository;

import com.clienthub.audit.entity.AuditEventEntity;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity,UUID> {
    List<AuditEventEntity> findTop100ByOrderByOccurredAtDesc();

    @Modifying
    @Query(value="INSERT INTO audit_events(id,application_id,actor,action,occurred_at) VALUES (:id,:applicationId,:actor,:action,:occurredAt) ON CONFLICT(id) DO NOTHING",nativeQuery=true)
    int insertIfAbsent(@Param("id") UUID id,@Param("applicationId") UUID applicationId,@Param("actor") String actor,
        @Param("action") String action,@Param("occurredAt") OffsetDateTime occurredAt);
}
