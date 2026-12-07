package com.enset.transferservice.command.controllers;

import com.enset.transferservice.commonapi.commands.CreateTransferCommand;
import com.enset.transferservice.commonapi.commands.UpdateTransferStatusCommand;
import com.enset.transferservice.commonapi.dtos.TransferRequestDTO;
import com.enset.transferservice.commonapi.enums.TransferStatus;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
@RequiredArgsConstructor
public class TransferCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<String> createTransfer(@RequestBody TransferRequestDTO dto) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                dto.beneficiaryId(),
                dto.sourceAccountRib(),
                dto.montant(),
                dto.description(),
                LocalDateTime.now(),
                dto.type()
        ));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<String> updateTransferStatus(
            @PathVariable String id,
            @RequestParam TransferStatus status) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, status));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception ex) {
        String message = ex.getCause() != null
                ? ex.getCause().getMessage()
                : ex.getMessage();

        return ResponseEntity.badRequest()
                .body(Map.of("error", message));
    }
}