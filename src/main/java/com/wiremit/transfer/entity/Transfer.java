package com.wiremit.transfer.entity;

import com.wiremit.transfer.enums.TransferStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** A money transfer requested by a customer to one of their saved recipients. */
@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Load related rows only when needed instead of for every transfer list.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fee;

    @Column(nullable = false, precision = 12, scale = 2)
    // Keep the charge recorded at creation time with its amount and fee components.
    private BigDecimal total;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    // Store readable status names instead of fragile enum positions such as 0 or 1.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransferStatus status = TransferStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Transfer() {
        // JPA uses this constructor when it reads a row from PostgreSQL.
    }

    /** Builds a pending transfer and snapshots the total charged for it. */
    public Transfer(Customer customer, Recipient recipient, BigDecimal amount, BigDecimal fee) {
        this.customer = customer;
        this.recipient = recipient;
        this.amount = amount;
        this.fee = fee;
        this.total = amount.add(fee);
    }

    /** Returns this transfer's ID. */
    public UUID getId() {
        return id;
    }

    /** Returns the sender associated with the transfer. */
    public Customer getCustomer() {
        return customer;
    }

    /** Returns the saved recipient of the transfer. */
    public Recipient getRecipient() {
        return recipient;
    }

    /** Returns the amount sent, excluding the fee. */
    public BigDecimal getAmount() {
        return amount;
    }

    /** Returns the fee recorded when the transfer was created. */
    public BigDecimal getFee() {
        return fee;
    }

    /** Returns the amount plus the recorded fee. */
    public BigDecimal getTotal() {
        return total;
    }

    /** Returns the transfer currency. */
    public String getCurrency() {
        return currency;
    }

    /** Returns the current transfer status. */
    public TransferStatus getStatus() {
        return status;
    }

    /** Changes a pending transfer to cancelled. */
    public void cancel() {
        status = TransferStatus.CANCELLED;
    }

    /** Returns the transfer creation time. */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Returns the time of its most recent update. */
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /** Initializes timestamps before the entity is inserted. */
    @PrePersist
    private void setTimestampsBeforeInsert() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = createdAt;
        }
    }

    /** Refreshes the update time whenever a persisted transfer changes. */
    @PreUpdate
    private void refreshUpdatedAtBeforeUpdate() {
        updatedAt = Instant.now();
    }
}
