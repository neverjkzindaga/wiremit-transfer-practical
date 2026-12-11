package com.wiremit.transfer.service;

import com.wiremit.transfer.dto.request.CreateTransferRequest;
import com.wiremit.transfer.dto.response.TransferResponse;
import com.wiremit.transfer.enums.TransferStatus;

import java.util.List;
import java.util.UUID;

/** Defines transfer operations used by the HTTP layer. */
public interface TransferService {

    /** Validates ownership, calculates the fee, and stores a new transfer. */
    TransferResponse create(CreateTransferRequest request);

    /** Looks up one transfer by its ID. */
    TransferResponse find(UUID transferId);

    /** Cancels a pending transfer. */
    TransferResponse cancel(UUID transferId);

    /** Lists transfers for a customer, optionally filtered by status. */
    List<TransferResponse> findCustomerTransfers(UUID customerId, TransferStatus status);
}
