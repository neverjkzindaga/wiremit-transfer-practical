package com.wiremit.transfer.repository;

import com.wiremit.transfer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Database access for customer records. */
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
}
