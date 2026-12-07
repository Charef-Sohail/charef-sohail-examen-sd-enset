package com.enset.transferservice.query.controllers;

import com.enset.transferservice.commonapi.dtos.TransferListResponse;
import com.enset.transferservice.commonapi.queries.GetAllTransfersQuery;
import com.enset.transferservice.commonapi.queries.GetTransferByIdQuery;
import com.enset.transferservice.commonapi.queries.GetTransfersByBeneficiaryIdQuery;
import com.enset.transferservice.query.entities.Transfer;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/transfers")
@RequiredArgsConstructor
public class TransferQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Transfer>> getAllTransfers() {
        return queryGateway.query(
                new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(TransferListResponse.class)
        ).thenApply(TransferListResponse::transfers);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> getTransferById(@PathVariable String id) {
        return queryGateway.query(
                new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)
        );
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> getTransfersByBeneficiaryId(@PathVariable String beneficiaryId) {
        return queryGateway.query(
                new GetTransfersByBeneficiaryIdQuery(beneficiaryId),
                ResponseTypes.instanceOf(TransferListResponse.class)
        ).thenApply(TransferListResponse::transfers);
    }
}