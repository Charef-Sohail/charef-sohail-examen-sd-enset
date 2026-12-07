package com.enset.chatbotservice.dtos;

public record BeneficiaryDTO(
        String id,
        String nom,
        String prenom,
        String rib,
        String type
) {}
