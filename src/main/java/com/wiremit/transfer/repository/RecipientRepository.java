package com.wiremit.transfer.repository;

import com.wiremit.transfer.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Database access for saved recipient records. */
public interface RecipientRepository extends JpaRepository<Recipient, UUID> {
}
