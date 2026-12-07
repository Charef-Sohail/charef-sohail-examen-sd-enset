package com.enset.beneficiaryservice.commonapi.dtos;

import com.enset.beneficiaryservice.query.entities.Beneficiary;

import java.util.List;

public record BeneficiaryListResponse(List<Beneficiary> beneficiaries) {}