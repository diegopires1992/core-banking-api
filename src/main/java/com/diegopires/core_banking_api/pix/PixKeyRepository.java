package com.diegopires.core_banking_api.pix;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PixKeyRepository extends JpaRepository<PixKey, Long> {
    List<PixKey> findByAccountId(Long accountId);
    Optional<PixKey> findByKeyValue(String keyValue);
    long countByAccountId(Long accountId);
}
