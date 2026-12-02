package com.techlabs.PPMS.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponseDto {

    // Secure (https) Cloudinary URL - send this in verificationDocUrl / proofDocUrl / attachmentUrl / invoiceDocUrl
    private String url;

    private String publicId;

    private String originalFileName;

    private String contentType;

    private Long size;

    private String resourceType;
}
