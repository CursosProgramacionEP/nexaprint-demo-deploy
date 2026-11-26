package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.PasswordRecovery;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PasswordRecoveryRepository extends JpaRepository<PasswordRecovery, String> {
    @Query("select p.email from PasswordRecovery p where p.codeHash = :hash")
    Optional<String> findEmailByTokenHash(@Param("hash") String hash);
}
