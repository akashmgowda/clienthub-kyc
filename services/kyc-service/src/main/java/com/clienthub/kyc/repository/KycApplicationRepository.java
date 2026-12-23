package com.clienthub.kyc.repository;
import com.clienthub.kyc.entity.*;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KycApplicationRepository extends JpaRepository<KycApplication, UUID> {
    java.util.List<KycApplication> findByOwnerEmailOrderByUpdatedAtDesc(String ownerEmail);
    java.util.List<KycApplication> findByStatusAndOwnerEmailNotOrderByUpdatedAtDesc(KycStatus status,String ownerEmail);
    java.util.Optional<KycApplication> findByIdAndOwnerEmail(UUID id,String ownerEmail);
}
