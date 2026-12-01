package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.EmployeeConcernRequestDto;
import com.techlabs.PPMS.dto.EmployeeConcernResponseDto;
import com.techlabs.PPMS.service.ConcernService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employee/concerns")
@RequiredArgsConstructor
public class EmployeeConcernController {

    private final ConcernService concernService;

    // Submit employee concern
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public ResponseEntity<EmployeeConcernResponseDto> createConcern(
            @Valid @RequestBody EmployeeConcernRequestDto requestDto,
            Authentication authentication
    ) {

        EmployeeConcernResponseDto response =
                concernService.createEmployeeConcern(
                        requestDto,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // View employee concerns
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public ResponseEntity<Page<EmployeeConcernResponseDto>> getEmployeeConcerns(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "concernId",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,

            Authentication authentication
    ) {

        Page<EmployeeConcernResponseDto> response =
                concernService.getEmployeeConcerns(
                        authentication.getName(),
                        pageable
                );

        return ResponseEntity.ok(response);
    }
}
