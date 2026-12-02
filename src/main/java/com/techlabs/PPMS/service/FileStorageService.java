package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.FileUploadResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    // Validates the file and uploads it to Cloudinary (max 3 attempts)
    FileUploadResponseDto uploadFile(MultipartFile file, String userEmail);

    // Ensures a document URL was produced by our upload API for this same user
    void validateDocUrl(String url, String userEmail);
}
