package com.wiremit.transfer.controller;

import com.wiremit.transfer.dto.response.TransferResponse;
import com.wiremit.transfer.enums.TransferStatus;
import com.wiremit.transfer.service.TransferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

/** Serves the transfer-history endpoints associated with a customer. */
@RestController
@RequestMapping("/customers")
public class CustomerTransferController {

    private static final Logger log = LoggerFactory.getLogger(CustomerTransferController.class);

    private final TransferService transferService;

    /** Receives the service that loads and filters customer transfers. */
    public CustomerTransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /** Lists one customer's transfers, optionally filtered by status. */
    @GetMapping("/{customerId}/transfers")
    public List<TransferResponse> findCustomerTransfers(
            @PathVariable UUID customerId,
            @RequestParam(required = false) TransferStatus status
    ) {
        log.debug("Received customer transfer history request; status filter provided={}", status != null);
        return transferService.findCustomerTransfers(customerId, status);
    }
}
