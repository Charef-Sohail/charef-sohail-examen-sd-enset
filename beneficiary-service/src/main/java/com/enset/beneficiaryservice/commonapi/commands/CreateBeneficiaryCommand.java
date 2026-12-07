package com.enset.beneficiaryservice.commonapi.commands;

import com.enset.beneficiaryservice.commonapi.enums.PersonType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class CreateBeneficiaryCommand {
    @TargetAggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;
}