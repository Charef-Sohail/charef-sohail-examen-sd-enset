package com.enset.beneficiaryservice.query.mcp;

import com.enset.beneficiaryservice.query.entities.Beneficiary;
import com.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryMcpTools {

    private final BeneficiaryRepository beneficiaryRepository;

    @Tool(description = "Récupérer la liste de tous les bénéficiaires enregistrés")
    public List<Beneficiary> getAllBeneficiaries() {
        return beneficiaryRepository.findAll();
    }

    @Tool(description = "Rechercher un bénéficiaire par son identifiant UUID")
    public Beneficiary getBeneficiaryById(@ToolParam(description = "ID du bénéficiaire") String id) {
        return beneficiaryRepository.findById(id).orElse(null);
    }

    @Bean
    public ToolCallbackProvider beneficiaryTools(BeneficiaryMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}