package com.enset.beneficiaryservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import com.enset.beneficiaryservice.commonapi.enums.PersonType;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiary {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;

    @Enumerated(EnumType.STRING)
    private PersonType type;
}