
package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.OrganizationConcernRespondRequestDto;
import com.techlabs.PPMS.dto.OrganizationConcernResponseDto;
import com.techlabs.PPMS.service.ConcernService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/org/concerns")
@RequiredArgsConstructor
public class OrganizationConcernController {

    private final ConcernService concernService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<Page<OrganizationConcernResponseDto>> getOrganizationConcerns(

            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "concernId",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable,

            Authentication authentication
    ) {

        Page<OrganizationConcernResponseDto> response =
                concernService.getOrganizationConcerns(
                        authentication.getName(),
                        pageable
                );

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{concernId}/respond")
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<OrganizationConcernResponseDto> respondToConcern(

            @PathVariable UUID concernId,

            @Valid @RequestBody OrganizationConcernRespondRequestDto requestDto,

            Authentication authentication
    ) {

        OrganizationConcernResponseDto response =
                concernService.respondToConcern(
                        concernId,
                        requestDto,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
