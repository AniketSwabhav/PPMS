package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.*;
import com.techlabs.PPMS.entity.*;
import com.techlabs.PPMS.enums.PayrollBatchStatus;
import com.techlabs.PPMS.event.PayrollBatchStatusChangedEvent;
import com.techlabs.PPMS.mapper.AdminPayrollBatchMapper;
import com.techlabs.PPMS.mapper.PayrollBatchMapper;
import com.techlabs.PPMS.mapper.SalarySlipMapper;
import com.techlabs.PPMS.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayrollBatchServiceImpl implements PayrollBatchService {


    private final OrganizationRepository organizationRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final PayrollBatchRepository payrollBatchRepository;
    private final SalarySlipRepository salarySlipRepository;
    private final PayrollBatchMapper payrollBatchMapper;
    private final AdminPayrollBatchMapper adminPayrollBatchMapper;
    private final SalarySlipMapper salarySlipMapper;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public PayrollBatchResponseDto createPayrollBatch(PayrollBatchRequestDto requestDto, String organizationEmail) {

        // 1. Validate payroll month and year
        YearMonth yearMonth;

        try {
            yearMonth = YearMonth.of(
                    requestDto.getPayYear(),
                    requestDto.getPayMonth()
            );
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payroll month or year"
            );
        }

        // 2. Get organization from logged-in user
        Organization organization = organizationRepository.findByUser_Email(organizationEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization not found"
                ));

        // 3. Prevent duplicate payroll batch for same month
        boolean batchExists = payrollBatchRepository.existsByOrganization_OrganizationIdAndPayMonthAndPayYear(
                organization.getOrganizationId(),
                requestDto.getPayMonth(),
                requestDto.getPayYear()
        );
        if (batchExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payroll batch already exists for this month"
            );
        }

        // 4. Get active employees of this organization
        List<Employee> employees = employeeRepository
                .findByOrganization_OrganizationIdAndUser_IsActiveTrue(
                        organization.getOrganizationId()
                );

        if (employees.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No active employees found"
            );
        }

        LocalDate payrollDate = yearMonth.atEndOfMonth();

        List<SalarySlip> salarySlips = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 5. Generate salary slips
        for (Employee employee : employees) {

            SalaryStructure salaryStructure =
                    salaryStructureRepository
                            .findByEmployee_EmployeeIdAndEffectiveFromLessThanEqual(
                                    employee.getEmployeeId(),
                                    payrollDate
                            )
                            .orElse(null);

            // Skip employees without an applicable salary structure
            if (salaryStructure == null) {
                continue;
            }

            BigDecimal netSalary = salaryStructure.getNetSalary();

            if (netSalary == null || netSalary.compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid net salary for employee: "
                                + employee.getEmployeeCode()
                );
            }

            SalarySlip salarySlip = new SalarySlip();

            salarySlip.setEmployee(employee);
            salarySlip.setBasic(salaryStructure.getBasicSalary());
            salarySlip.setHra(salaryStructure.getHra());
            salarySlip.setDa(salaryStructure.getDa());
            salarySlip.setPf(salaryStructure.getPf());
            salarySlip.setAllowances(salaryStructure.getOtherAllowances());
            salarySlip.setNetSalary(netSalary);

            // Payment date and transaction reference are assigned
            // when the salary is actually disbursed.
            salarySlip.setPaymentDate(null);
            salarySlip.setTransactionRef(null);

            salarySlips.add(salarySlip);
            totalAmount = totalAmount.add(netSalary);
        }

        if (salarySlips.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No active employees have an applicable salary structure"
            );
        }

        // 6. Create payroll batch
        PayrollBatch payrollBatch = new PayrollBatch();

        payrollBatch.setOrganization(organization);
        payrollBatch.setPayMonth(requestDto.getPayMonth());
        payrollBatch.setPayYear(requestDto.getPayYear());
        payrollBatch.setTotalAmount(totalAmount);
        payrollBatch.setStatus(PayrollBatchStatus.PENDING);

        PayrollBatch savedBatch =
                payrollBatchRepository.save(payrollBatch);

        // 7. Associate every salary slip with this batch
        for (SalarySlip salarySlip : salarySlips) {
            salarySlip.setPayrollBatch(savedBatch);
        }

        salarySlipRepository.saveAll(salarySlips);

        // 8. Prepare response
        PayrollBatchResponseDto response =
                payrollBatchMapper.toResponseDto(savedBatch);

        response.setTotalEmployees(salarySlips.size());

        return response;
    }

    @Override
    @Transactional
    public Page<AdminPayrollBatchResponseDto> getAllPayrollBatches(Pageable pageable) {

        Page<PayrollBatch> payrollBatches =
                payrollBatchRepository.findAll(pageable);

        return payrollBatches.map(
                adminPayrollBatchMapper::toResponseDto
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdminPayrollBatchDetailResponseDto getPayrollBatchDetails(UUID batchId) {

        // 1. Find payroll batch
        PayrollBatch payrollBatch = payrollBatchRepository
                .findById(batchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payroll batch not found"
                ));

        // 2. Fetch salary slips belonging to this batch
        List<SalarySlip> salarySlips =
                salarySlipRepository.findByPayrollBatch_BatchId(batchId);

        // 3. Convert payroll batch entity to response DTO
        AdminPayrollBatchDetailResponseDto response =
                adminPayrollBatchMapper.toDetailResponseDto(payrollBatch);

        // 4. Convert salary slip entities to DTOs
        List<SalarySlipResponseDto> salarySlipResponses =
                salarySlips.stream()
                        .map(salarySlipMapper::toResponseDto)
                        .toList();

        // 5. Set employee count and salary slip details
        response.setTotalEmployees(salarySlipResponses.size());
        response.setSalarySlips(salarySlipResponses);

        return response;
    }


    @Override
    @Transactional
    public void updatePayrollBatchStatus(UUID batchId, PayrollBatchStatusUpdateDto requestDto, String adminEmail)
    {

        // 1. Find payroll batch
        PayrollBatch payrollBatch = payrollBatchRepository.findById(batchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payroll batch not found"
                ));

        // 2. Only PENDING batches can be reviewed
        if (payrollBatch.getStatus() != PayrollBatchStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending payroll batches can be reviewed"
            );
        }

        // 3. Allow only APPROVED or REJECTED
        PayrollBatchStatus newStatus = requestDto.getStatus();

        if (newStatus != PayrollBatchStatus.APPROVED
                && newStatus != PayrollBatchStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be APPROVED or REJECTED"
            );
        }

        // 4. Rejection reason is mandatory when rejecting
        if (newStatus == PayrollBatchStatus.REJECTED
                && (requestDto.getRejectionReason() == null
                || requestDto.getRejectionReason().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rejection reason is required"
            );
        }

        // 5. Find logged-in Bank Admin
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin user not found"
                ));

        // 6. Update payroll batch
        payrollBatch.setStatus(newStatus);
        payrollBatch.setApprovedBy(admin);

        if (newStatus == PayrollBatchStatus.REJECTED) {
            payrollBatch.setRejectionReason(
                    requestDto.getRejectionReason().trim()
            );
        } else {
            payrollBatch.setRejectionReason(null);
        }

        // 7. Save changes
        payrollBatchRepository.save(payrollBatch);

        // 8. Notify the organization by email (sent only after the transaction commits)
        Organization organization = payrollBatch.getOrganization();

        eventPublisher.publishEvent(new PayrollBatchStatusChangedEvent(
                payrollBatch.getBatchId(),
                organization.getName(),
                organization.getUser().getEmail(),
                payrollBatch.getPayMonth(),
                payrollBatch.getPayYear(),
                payrollBatch.getTotalAmount(),
                payrollBatch.getStatus(),
                payrollBatch.getRejectionReason()
        ));
    }


    @Override
    @Transactional
    public SalarySlipResponseDto confirmSalaryPayment(
            UUID batchId,
            UUID slipId,
            SalaryPaymentConfirmationDto requestDto
    ) {

        // 1. Find payroll batch
        PayrollBatch payrollBatch = payrollBatchRepository.findById(batchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payroll batch not found"
                ));

        // 2. Payment is allowed only for approved batches
        if (payrollBatch.getStatus() != PayrollBatchStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Salary payment can only be recorded for approved payroll batches"
            );
        }

        // 3. Find salary slip belonging to this batch
        SalarySlip salarySlip = salarySlipRepository
                .findBySlipIdAndPayrollBatch_BatchId(slipId, batchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Salary slip not found in this payroll batch"
                ));

        // 4. Prevent duplicate payment confirmation
        if (salarySlip.getPaymentDate() != null
                || salarySlip.getTransactionRef() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment has already been recorded for this salary slip"
            );
        }

        // 5. Prevent duplicate transaction reference
        String transactionRef = requestDto.getTransactionRef().trim();

        if (salarySlipRepository.existsByTransactionRef(transactionRef)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transaction reference already exists"
            );
        }

        // 6. Record payment details
        salarySlip.setTransactionRef(transactionRef);
        salarySlip.setPaymentDate(LocalDate.now());

        salarySlipRepository.saveAndFlush(salarySlip);

        // 7. Check whether all salary slips are paid
        long unpaidSlips =
                salarySlipRepository
                        .countByPayrollBatch_BatchIdAndPaymentDateIsNull(batchId);

        // 8. Mark batch DISBURSED when all payments are completed
        if (unpaidSlips == 0) {
            payrollBatch.setStatus(PayrollBatchStatus.DISBURSED);
            payrollBatchRepository.save(payrollBatch);
        }

        // 9. Return updated salary slip
        return salarySlipMapper.toResponseDto(salarySlip);
    }


}

