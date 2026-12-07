package com.enset.beneficiaryservice.query.handlers;

import lombok.RequiredArgsConstructor;
import com.enset.beneficiaryservice.commonapi.dtos.BeneficiaryListResponse;
import com.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import com.enset.beneficiaryservice.commonapi.events.BeneficiaryUpdatedEvent;
import com.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import com.enset.beneficiaryservice.query.entities.Beneficiary;
import com.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        Beneficiary beneficiary = Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .type(event.getType())
                .build();
        beneficiaryRepository.save(beneficiary);
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        Beneficiary beneficiary = beneficiaryRepository.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable"));
        beneficiary.setNom(event.getNom());
        beneficiary.setPrenom(event.getPrenom());
        beneficiary.setRib(event.getRib());
        beneficiary.setType(event.getType());
        beneficiaryRepository.save(beneficiary);
    }

    @QueryHandler
    public BeneficiaryListResponse handle(GetAllBeneficiariesQuery query) {
        return new BeneficiaryListResponse(beneficiaryRepository.findAll());
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable"));
    }
}