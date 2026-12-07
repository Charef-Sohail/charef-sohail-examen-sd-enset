package com.enset.transferservice.commonapi.commands;

import com.enset.transferservice.commonapi.enums.TransferType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

@Getter @AllArgsConstructor
public class CreateTransferCommand {
    @TargetAggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceAccountRib;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
}