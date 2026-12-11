package com.wiremit.transfer.service.impl;

import com.wiremit.transfer.dto.request.CreateTransferRequest;
import com.wiremit.transfer.dto.response.TransferResponse;
import com.wiremit.transfer.entity.Customer;
import com.wiremit.transfer.entity.Recipient;
import com.wiremit.transfer.entity.Transfer;
import com.wiremit.transfer.enums.TransferStatus;
import com.wiremit.transfer.exception.ApiException;
import com.wiremit.transfer.repository.CustomerRepository;
import com.wiremit.transfer.repository.RecipientRepository;
import com.wiremit.transfer.repository.TransferRepository;
import com.wiremit.transfer.service.TransferFeeCalculator;
import com.wiremit.transfer.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Implements transfer validation and persistence using the repository layer. */
@Service
public class TransferServiceImpl implements TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;
    private final TransferFeeCalculator feeCalculator;

    /** Receives the repositories and fee calculator needed by transfer operations. */
    public TransferServiceImpl(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository,
            TransferFeeCalculator feeCalculator
    ) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
        this.feeCalculator = feeCalculator;
    }

    /** Saves a new transfer after checking the sender and recipient records. */
    @Override
    @Transactional
    public TransferResponse create(CreateTransferRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Customer does not exist."));
        Recipient recipient = recipientRepository.findById(request.recipientId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Recipient does not exist."));

        // A recipient ID by itself is not enough; the sender must own that saved recipient.
        if (!recipient.getCustomer().getId().equals(customer.getId())) {
            log.warn("Rejected transfer creation because the recipient belongs to another customer");
            throw new ApiException(HttpStatus.BAD_REQUEST, "Recipient does not belong to this customer.");
        }

        // Save the fee with the transfer so later fee-rule changes do not rewrite old totals.
        BigDecimal fee = feeCalculator.calculateFee(request.amount());
        Transfer transfer = new Transfer(customer, recipient, request.amount(), fee);
        Transfer savedTransfer = transferRepository.save(transfer);
        log.info("Created transfer {}", savedTransfer.getId());
        return TransferResponse.from(savedTransfer);
    }

    /** Finds a transfer and converts it to the API response shape. */
    @Override
    @Transactional(readOnly = true)
    public TransferResponse find(UUID transferId) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transfer was not found."));
        return TransferResponse.from(transfer);
    }

    /** Enforces the pending-only cancellation rule before changing status. */
    @Override
    @Transactional
    public TransferResponse cancel(UUID transferId) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transfer was not found."));

        if (transfer.getStatus() != TransferStatus.PENDING) {
            log.warn("Rejected cancellation because transfer status is {}", transfer.getStatus());
            throw new ApiException(HttpStatus.CONFLICT, "Only pending transfers can be cancelled.");
        }

        transfer.cancel();
        log.info("Cancelled transfer {}", transfer.getId());
        return TransferResponse.from(transfer);
    }

    /** Checks the customer exists, then returns their matching transfers. */
    @Override
    @Transactional(readOnly = true)
    public List<TransferResponse> findCustomerTransfers(UUID customerId, TransferStatus status) {
        log.debug("Loading customer transfer history; status filter provided={}", status != null);
        if (!customerRepository.existsById(customerId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Customer was not found.");
        }

        List<Transfer> transfers = status == null
                ? transferRepository.findByCustomer_IdOrderByCreatedAtDesc(customerId)
                : transferRepository.findByCustomer_IdAndStatusOrderByCreatedAtDesc(customerId, status);

        return transfers.stream().map(TransferResponse::from).toList();
    }
}
