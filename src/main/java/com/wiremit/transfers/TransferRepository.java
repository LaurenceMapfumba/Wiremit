package com.wiremit.transfers;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    List<Transfer> findAllByCustomer_Id(Long customerId);
}
