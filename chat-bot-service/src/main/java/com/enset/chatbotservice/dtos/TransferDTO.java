package com.enset.chatbotservice.dtos;

import java.time.LocalDateTime;

public record TransferDTO(
        String id,
        String beneficiaryId,
        String sourceAccountRib,
        double montant,
        String description,
        LocalDateTime date,
        String type,
        String etat
) {}