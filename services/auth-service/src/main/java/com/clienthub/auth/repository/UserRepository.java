package com.clienthub.auth.repository;

import com.clienthub.auth.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface UserRepository extends JpaRepository<User,String> {
    Optional<User> findByEmailAndEnabledTrue(String email);

    @Modifying
    @Transactional
    @Query(value="INSERT INTO app_users(email,password_hash,role) VALUES (:email,:hash,:role) ON CONFLICT(email) DO NOTHING", nativeQuery=true)
    int insertIfAbsent(@Param("email") String email, @Param("hash") String hash, @Param("role") String role);
}
