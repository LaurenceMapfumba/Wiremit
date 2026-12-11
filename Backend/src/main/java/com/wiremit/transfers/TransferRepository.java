package com.wiremit.transfers;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    List<Transfer> findAllByCustomer_IdOrderByCreatedAtDesc(Long customerId);

    List<Transfer> findAllByCustomer_UsernameOrderByCreatedAtDesc(String username);

    List<Transfer> findAllByCustomer_IdAndStatusOrderByCreatedAtDesc(
            Long customerId, TransferStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select transfer from Transfer transfer where transfer.id = :id")
    Optional<Transfer> findByIdForUpdate(@Param("id") Long id);
}
