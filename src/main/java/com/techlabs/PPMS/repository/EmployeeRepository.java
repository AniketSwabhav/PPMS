package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    boolean existsByEmployeeCodeAndOrganization_OrganizationId(
            String employeeCode,
            UUID organizationId
    );

    Page<Employee> findByOrganization_OrganizationId(
            UUID organizationId,
            Pageable pageable
    );

    Page<Employee> findByOrganization_OrganizationIdAndEmployeeCodeContainingIgnoreCase(
            UUID organizationId,
            String employeeCode,
            Pageable pageable1    );

    Optional<Employee> findByEmployeeIdAndOrganization_User_Email(
            UUID employeeId,
            String email
    );

    Optional<Employee> findByUser_Email(String email);


    List<Employee> findByOrganization_OrganizationIdAndUser_IsActiveTrue(UUID organizationId);

}
