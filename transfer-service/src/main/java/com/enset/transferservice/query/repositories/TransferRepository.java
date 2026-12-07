package com.enset.transferservice.query.repositories;

import com.enset.transferservice.query.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);
}