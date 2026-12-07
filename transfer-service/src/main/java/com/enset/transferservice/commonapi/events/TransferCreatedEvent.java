package com.enset.transferservice.commonapi.events;

import com.enset.transferservice.commonapi.enums.TransferStatus;
import com.enset.transferservice.commonapi.enums.TransferType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter @AllArgsConstructor @NoArgsConstructor
public class TransferCreatedEvent {
    private String id;
    private String beneficiaryId;
    private String sourceAccountRib;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus etat;
}