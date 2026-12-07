package com.enset.transferservice.query.entities;

import com.enset.transferservice.commonapi.enums.TransferStatus;
import com.enset.transferservice.commonapi.enums.TransferType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceAccountRib;
    private double montant;
    private String description;
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    private TransferStatus etat;
}