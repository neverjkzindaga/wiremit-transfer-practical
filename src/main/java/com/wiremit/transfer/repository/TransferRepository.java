package com.wiremit.transfer.repository;

import com.wiremit.transfer.entity.Transfer;
import com.wiremit.transfer.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Database access and customer/status queries for transfers. */
public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    /** Returns every transfer for one customer, newest first. */
    List<Transfer> findByCustomer_IdOrderByCreatedAtDesc(UUID customerId);

    /** Returns one customer's transfers in the requested status, newest first. */
    List<Transfer> findByCustomer_IdAndStatusOrderByCreatedAtDesc(UUID customerId, TransferStatus status);
}
