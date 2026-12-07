package com.enset.beneficiaryservice.commonapi.events;

import com.enset.beneficiaryservice.commonapi.enums.PersonType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BeneficiaryUpdatedEvent {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;
}