package com.enset.beneficiaryservice.commonapi.dtos;


import com.enset.beneficiaryservice.commonapi.enums.PersonType;

public record BeneficiaryRequestDTO(
        String nom,
        String prenom,
        String rib,
        PersonType type
) {}