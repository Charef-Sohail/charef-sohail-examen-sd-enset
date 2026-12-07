package com.enset.beneficiaryservice.command.aggregates;

import lombok.NoArgsConstructor;
import com.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.commands.UpdateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.enums.PersonType;
import com.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import com.enset.beneficiaryservice.commonapi.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String beneficiaryId;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        if (command.getNom() == null || command.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du bénéficiaire est obligatoire.");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire.");
        }
        if (!isValidRib(command.getRib())) {
            throw new IllegalArgumentException("RIB invalide : le RIB doit contenir exactement 24 chiffres.");
        }

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.beneficiaryId = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        if (!isValidRib(command.getRib())) {
            throw new IllegalArgumentException("RIB invalide : le RIB doit contenir exactement 24 chiffres.");
        }
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                this.beneficiaryId,
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }


    private boolean isValidRib(String rib) {
        if (rib == null) return false;
        String cleanedRib = rib.replaceAll("\\s+", "");
        return cleanedRib.matches("\\d{24}") && !cleanedRib.startsWith("0000");
    }
}