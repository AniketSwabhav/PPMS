package com.techlabs.PPMS.entity;

import com.techlabs.PPMS.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@RequiredArgsConstructor
@Data
@Entity
@Table(name = "organizations")
public class Organization {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "organization_id", length = 36)
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    @Column(name = "bank_account_number", nullable = false)
    private String bankAccountNumber;

    @Column(name = "ifsc_code", nullable = false, length = 15)
    private String ifscCode;

    @Column(name = "verification_doc_url", length = 500)
    private String verificationDocUrl;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;


}
