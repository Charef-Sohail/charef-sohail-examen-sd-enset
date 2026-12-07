package com.enset.transferservice.commonapi.commands;

import com.enset.transferservice.commonapi.enums.TransferStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class UpdateTransferStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private TransferStatus newStatus;
}