package com.enset.chatbotservice.mcp;

import com.enset.chatbotservice.dtos.BeneficiaryDTO;
import com.enset.chatbotservice.dtos.TransferDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class BankMcpTools {

    private final RestClient beneficiaryRestClient;
    private final RestClient transferRestClient;

    public BankMcpTools(RestClient.Builder builder) {
        this.beneficiaryRestClient = builder.baseUrl("http://localhost:8081").build();
        this.transferRestClient = builder.baseUrl("http://localhost:8082").build();
    }

    @Tool(description = "Récupérer la liste complète de tous les bénéficiaires enregistrés dans la banque")
    public List<BeneficiaryDTO> getAllBeneficiaries() {
        return beneficiaryRestClient.get()
                .uri("/query/beneficiaries")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    @Tool(description = "Rechercher un bénéficiaire précis par son identifiant unique (id)")
    public BeneficiaryDTO getBeneficiaryById(
            @ToolParam(description = "Identifiant UUID du bénéficiaire") String id) {
        return beneficiaryRestClient.get()
                .uri("/query/beneficiaries/{id}", id)
                .retrieve()
                .body(BeneficiaryDTO.class);
    }

    @Tool(description = "Récupérer l'historique complet de tous les virements bancaires")
    public List<TransferDTO> getAllTransfers() {
        return transferRestClient.get()
                .uri("/query/transfers")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    @Tool(description = "Récupérer tous les virements associés à un bénéficiaire donné via son beneficiaryId")
    public List<TransferDTO> getTransfersByBeneficiaryId(
            @ToolParam(description = "Identifiant UUID du bénéficiaire") String beneficiaryId) {
        return transferRestClient.get()
                .uri("/query/transfers/beneficiary/{beneficiaryId}", beneficiaryId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}