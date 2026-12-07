package com.enset.transferservice.commonapi.dtos;

import com.enset.transferservice.query.entities.Transfer;
import java.util.List;

public record TransferListResponse(List<Transfer> transfers) {}