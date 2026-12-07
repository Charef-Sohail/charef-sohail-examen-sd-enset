package com.enset.transferservice.query.handlers;

import com.enset.transferservice.commonapi.dtos.TransferListResponse;
import com.enset.transferservice.commonapi.events.TransferCreatedEvent;
import com.enset.transferservice.commonapi.events.TransferStatusUpdatedEvent;
import com.enset.transferservice.commonapi.queries.GetAllTransfersQuery;
import com.enset.transferservice.commonapi.queries.GetTransferByIdQuery;
import com.enset.transferservice.commonapi.queries.GetTransfersByBeneficiaryIdQuery;
import com.enset.transferservice.query.entities.Transfer;
import com.enset.transferservice.query.repositories.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransferEventHandler {

    private final TransferRepository transferRepository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        Transfer transfer = Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceAccountRib(event.getSourceAccountRib())
                .montant(event.getMontant())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .etat(event.getEtat())
                .build();
        transferRepository.save(transfer);
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        Transfer transfer = transferRepository.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable"));
        transfer.setEtat(event.getEtat());
        transferRepository.save(transfer);
    }

    @QueryHandler
    public TransferListResponse handle(GetAllTransfersQuery query) {
        return new TransferListResponse(transferRepository.findAll());
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {
        return transferRepository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Virement introuvable"));
    }

    @QueryHandler
    public TransferListResponse handle(GetTransfersByBeneficiaryIdQuery query) {
        return new TransferListResponse(transferRepository.findByBeneficiaryId(query.beneficiaryId()));
    }
}