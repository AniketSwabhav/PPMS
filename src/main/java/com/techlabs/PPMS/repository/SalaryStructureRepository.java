package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface SalaryStructureRepository
        extends JpaRepository<SalaryStructure, UUID> {

    Optional<SalaryStructure> findByEmployee_EmployeeId(UUID employeeId);


    Optional<SalaryStructure> findByEmployee_EmployeeIdAndEffectiveFromLessThanEqual(
            UUID employeeId,
            LocalDate payrollDate
    );

}