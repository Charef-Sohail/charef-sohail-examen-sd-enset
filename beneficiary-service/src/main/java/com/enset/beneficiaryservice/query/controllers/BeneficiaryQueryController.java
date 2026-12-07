package com.enset.beneficiaryservice.query.controllers;

import lombok.RequiredArgsConstructor;
import com.enset.beneficiaryservice.commonapi.dtos.BeneficiaryListResponse;
import com.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import com.enset.beneficiaryservice.query.entities.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Beneficiary>> getAllBeneficiaries() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(BeneficiaryListResponse.class)
        ).thenApply((java.util.function.Function<? super BeneficiaryListResponse, ? extends List<Beneficiary>>) BeneficiaryListResponse::beneficiaries);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> getBeneficiaryById(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        );
    }
}