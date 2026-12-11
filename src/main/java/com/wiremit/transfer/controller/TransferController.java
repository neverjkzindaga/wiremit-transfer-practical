package com.wiremit.transfer.controller;

import com.wiremit.transfer.dto.request.CreateTransferRequest;
import com.wiremit.transfer.dto.response.TransferResponse;
import com.wiremit.transfer.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.UUID;

/** Maps HTTP requests to transfer service operations. */
@RestController
@RequestMapping("/transfers")
public class TransferController {

    private static final Logger log = LoggerFactory.getLogger(TransferController.class);

    private final TransferService transferService;

    /** Receives a validated request and returns the saved transfer with its URL. */
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /** Creates a pending transfer after request validation succeeds. */
    @PostMapping
    public ResponseEntity<TransferResponse> create(@Valid @RequestBody CreateTransferRequest request) {
        log.debug("Received POST /transfers request");
        TransferResponse created = transferService.create(request);
        return ResponseEntity.created(URI.create("/transfers/" + created.id())).body(created);
    }

    /** Returns the requested transfer, or a not-found response. */
    @GetMapping("/{transferId}")
    public TransferResponse find(@PathVariable UUID transferId) {
        log.debug("Received GET /transfers/{} request", transferId);
        return transferService.find(transferId);
    }

    /** Cancels a transfer only when its current status allows cancellation. */
    @PatchMapping("/{transferId}/cancel")
    public TransferResponse cancel(@PathVariable UUID transferId) {
        log.debug("Received PATCH /transfers/{}/cancel request", transferId);
        return transferService.cancel(transferId);
    }
}
