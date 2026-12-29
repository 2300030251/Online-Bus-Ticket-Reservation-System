package com.busconnect.bus.repository;

import com.busconnect.bus.entity.BusOperator;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BusOperatorRepository extends JpaRepository<BusOperator, Long> {
    Optional<BusOperator> findByCompanyNameIgnoreCase(String companyName);
    List<BusOperator> findByOwnerEmailIgnoreCase(String ownerEmail);
}
