package com.enset.transferservice.commonapi.events;

import com.enset.transferservice.commonapi.enums.TransferStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class TransferStatusUpdatedEvent {
    private String id;
    private TransferStatus etat;
}