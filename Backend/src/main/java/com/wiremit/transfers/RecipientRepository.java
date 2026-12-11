package com.wiremit.transfers;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    List<Recipient> findAllByCustomer_Username(String username);

    List<Recipient> findAllByCustomer_Id(Long customerId);

    Optional<Recipient> findByIdAndCustomer_Username(Long id, String username);

    Optional<Recipient> findByIdAndCustomer_Id(Long id, Long customerId);
}
