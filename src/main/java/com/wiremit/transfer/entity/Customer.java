package com.wiremit.transfer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** A person who can send transfers through the service. */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    // UUIDs let the app create IDs without a database sequence table.
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Customer() {
        // JPA uses this constructor when it reads a row from PostgreSQL.
    }

    /** Creates a customer entity from the required profile fields. */
    public Customer(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    /** Returns the database-generated customer ID. */
    public UUID getId() {
        return id;
    }

    /** Returns the customer's full name. */
    public String getFullName() {
        return fullName;
    }

    /** Returns the customer's email address. */
    public String getEmail() {
        return email;
    }

    /** Returns when this customer record was created. */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Sets the creation time when Hibernate first saves the customer. */
    @PrePersist
    private void setCreatedAtBeforeInsert() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
