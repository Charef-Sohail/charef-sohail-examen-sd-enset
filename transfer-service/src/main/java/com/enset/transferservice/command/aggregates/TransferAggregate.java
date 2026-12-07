package com.enset.transferservice.command.aggregates;

import com.enset.transferservice.commonapi.commands.CreateTransferCommand;
import com.enset.transferservice.commonapi.commands.UpdateTransferStatusCommand;
import com.enset.transferservice.commonapi.enums.TransferStatus;
import com.enset.transferservice.commonapi.enums.TransferType;
import com.enset.transferservice.commonapi.events.TransferCreatedEvent;
import com.enset.transferservice.commonapi.events.TransferStatusUpdatedEvent;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;

@Aggregate
@NoArgsConstructor
public class TransferAggregate {

    @AggregateIdentifier
    private String transferId;
    private String beneficiaryId;
    private String sourceAccountRib;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus etat;

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new IllegalArgumentException("L'identifiant du bénéficiaire est obligatoire.");
        }
        if (command.getMontant() <= 100.0) {
            throw new IllegalArgumentException("Montant invalide : le virement doit être strictement supérieur à 100 DH.");
        }
        if (!hasSufficientBalance(command.getSourceAccountRib(), command.getMontant())) {
            throw new IllegalStateException("Solde insuffisant sur le compte source pour exécuter ce virement.");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.getId(),
                command.getBeneficiaryId(),
                command.getSourceAccountRib(),
                command.getMontant(),
                command.getDescription(),
                command.getDate(),
                command.getType() != null ? command.getType() : TransferType.NORMAL,
                TransferStatus.PENDING
        ));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.transferId = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceAccountRib = event.getSourceAccountRib();
        this.montant = event.getMontant();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.etat = event.getEtat();
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (!isTransitionAllowed(this.etat, command.getNewStatus())) {
            throw new IllegalStateException(
                    "Transition d'état interdite : impossible de passer de " + this.etat + " à " + command.getNewStatus()
            );
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(this.transferId, command.getNewStatus()));
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.etat = event.getEtat();
    }

    /**
     * Simulation de la vérification du solde du compte débité.
     * Pour le POC : tout compte est crédité de 50 000 DH (sauf un RIB commençant par "9999" qui simule un compte à faible solde de 500 DH).
     */
    private boolean hasSufficientBalance(String sourceAccountRib, double montant) {
        if (sourceAccountRib == null || sourceAccountRib.isBlank()) {
            return false;
        }
        double simulatedBalance = sourceAccountRib.startsWith("9999") ? 500.0 : 50000.0;
        return simulatedBalance >= montant;
    }

    /**
     * Règles de transition d'état :
     * - Un virement PENDING peut passer à EXECUTED, REJECTED ou CANCELED.
     * - Une fois EXECUTED, REJECTED ou CANCELED, aucun changement d'état n'est autorisé.
     */
    private boolean isTransitionAllowed(TransferStatus currentStatus, TransferStatus targetStatus) {
        if (targetStatus == null || currentStatus == targetStatus) {
            return false;
        }
        return currentStatus == TransferStatus.PENDING && (
                targetStatus == TransferStatus.EXECUTED ||
                        targetStatus == TransferStatus.REJECTED ||
                        targetStatus == TransferStatus.CANCELED
        );
    }
}