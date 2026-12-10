package com.wiremit.transfer.recipient;

import com.wiremit.transfer.customer.Customer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** A saved transfer destination belonging to one customer. */
@Entity
@Table(name = "recipients")
public class Recipient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Load the customer only when a caller needs it, not for every recipient query.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "mobile_number", nullable = false, length = 20)
    private String mobileNumber;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Recipient() {
        // JPA uses this constructor when it reads a row from PostgreSQL.
    }

    public Recipient(Customer customer, String fullName, String mobileNumber) {
        this.customer = customer;
        this.fullName = fullName;
        this.mobileNumber = mobileNumber;
    }

    public UUID getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    private void setCreatedAtBeforeInsert() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
