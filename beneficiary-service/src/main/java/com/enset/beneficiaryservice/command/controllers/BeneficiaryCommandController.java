package com.enset.beneficiaryservice.command.controllers;

import lombok.RequiredArgsConstructor;
import com.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.commands.UpdateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.dtos.BeneficiaryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryCommandController {
    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<String> createBeneficiary(@RequestBody BeneficiaryRequestDTO dto) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                dto.nom(),
                dto.prenom(),
                dto.rib(),
                dto.type()
        ));
    }

    @PutMapping("/{id}")
    public CompletableFuture<String> updateBeneficiary(@PathVariable String id, @RequestBody BeneficiaryRequestDTO dto) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                id,
                dto.nom(),
                dto.prenom(),
                dto.rib(),
                dto.type()
        ));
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