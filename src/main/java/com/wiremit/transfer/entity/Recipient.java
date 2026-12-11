package com.wiremit.transfer.entity;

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

    /** Creates a saved destination for the specified customer. */
    public Recipient(Customer customer, String fullName, String mobileNumber) {
        this.customer = customer;
        this.fullName = fullName;
        this.mobileNumber = mobileNumber;
    }

    /** Returns the database-generated recipient ID. */
    public UUID getId() {
        return id;
    }

    /** Returns the customer who owns this recipient. */
    public Customer getCustomer() {
        return customer;
    }

    /** Returns the recipient's name. */
    public String getFullName() {
        return fullName;
    }

    /** Returns the recipient's mobile number. */
    public String getMobileNumber() {
        return mobileNumber;
    }

    /** Returns when this saved recipient was created. */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Sets the creation time when Hibernate first saves the recipient. */
    @PrePersist
    private void setCreatedAtBeforeInsert() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
