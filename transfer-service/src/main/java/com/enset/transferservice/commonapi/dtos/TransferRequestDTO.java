package com.enset.transferservice.commonapi.dtos;

import com.enset.transferservice.commonapi.enums.TransferType;

public record TransferRequestDTO(
        String beneficiaryId,
        String sourceAccountRib,
        double montant,
        String description,
        TransferType type
) {}