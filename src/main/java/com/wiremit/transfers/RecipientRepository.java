package com.wiremit.transfers;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    List<Recipient> findAllByCustomerUsername(String customerUsername);

    Optional<Recipient> findByIdAndCustomerUsername(Long id, String customerUsername);
}
