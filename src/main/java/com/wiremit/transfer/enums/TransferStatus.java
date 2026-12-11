package com.wiremit.transfer.enums;

/** The states a transfer can have in this first version of the service. */
public enum TransferStatus {
    /** Created but not yet paid. */
    PENDING,
    /** Payment has been received. */
    PAID,
    /** The transfer attempt did not complete successfully. */
    FAILED,
    /** Cancelled before payment. */
    CANCELLED
}
