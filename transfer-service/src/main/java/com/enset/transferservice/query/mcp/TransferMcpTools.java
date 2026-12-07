package com.enset.transferservice.query.mcp;

import com.enset.transferservice.query.entities.Transfer;
import com.enset.transferservice.query.repositories.TransferRepository;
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
public class TransferMcpTools {

    private final TransferRepository transferRepository;

    @Tool(description = "Récupérer tous les virements bancaires")
    public List<Transfer> getAllTransfers() {
        return transferRepository.findAll();
    }

    @Tool(description = "Récupérer les virements d'un bénéficiaire spécifique")
    public List<Transfer> getTransfersByBeneficiaryId(@ToolParam(description = "ID du bénéficiaire") String beneficiaryId) {
        return transferRepository.findByBeneficiaryId(beneficiaryId);
    }

    @Bean
    public ToolCallbackProvider transferTools(TransferMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}