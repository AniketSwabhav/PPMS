package com.techlabs.PPMS.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.techlabs.PPMS.dto.FileUploadResponseDto;
import com.techlabs.PPMS.entity.User;
import com.techlabs.PPMS.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final int MAX_UPLOAD_ATTEMPTS = 3;
    private static final String CLOUDINARY_HOST = "res.cloudinary.com";

    // Allowed extension -> allowed content types
    private static final Map<String, Set<String>> ALLOWED_TYPES = Map.of(
            "jpg", Set.of("image/jpeg"),
            "jpeg", Set.of("image/jpeg"),
            "png", Set.of("image/png"),
            "webp", Set.of("image/webp"),
            "pdf", Set.of("application/pdf"),
            "doc", Set.of("application/msword"),
            "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    );

    private final Cloudinary cloudinary;
    private final UserRepository userRepository;

    @Value("${cloudinary.folder:ppms}")
    private String baseFolder;

    // Cloudinary errors that will fail the same way on every attempt - no point retrying them
    private static final List<String> NON_RETRYABLE_ERRORS = List.of(
            "invalid signature",
            "invalid api_key",
            "unknown api key",
            "api_secret mismatch",
            "must supply",
            "invalid cloud_name",
            "missing required parameter",
            "file size too large",
            "invalid image file",
            "unsupported"
    );

    // 3 attempts in total = 1 first try + 2 retries, waiting 500 ms then 1 s.
    // Retries network problems and Cloudinary server errors, not permanent errors like bad credentials.
    private final RetryTemplate retryTemplate = new RetryTemplate(
            RetryPolicy.builder()
                    .maxRetries(MAX_UPLOAD_ATTEMPTS - 1)
                    .delay(Duration.ofMillis(500))
                    .multiplier(2)
                    .predicate(FileStorageServiceImpl::isRetryable)
                    .build()
    );

    private static boolean isRetryable(Throwable error) {
        String message = error.getMessage() == null ? "" : error.getMessage().toLowerCase(Locale.ROOT);
        return NON_RETRYABLE_ERRORS.stream().noneMatch(message::contains);
    }

    @Override
    public FileUploadResponseDto uploadFile(MultipartFile file, String userEmail) {

        // 1. Validate file
        String extension = validateFile(file);

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file");
        }

        if (!matchesFileSignature(extension, bytes)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File content does not match its ." + extension + " extension"
            );
        }

        ensureCloudinaryConfigured();

        // 2. Each user gets their own folder: ppms/<userId>/
        User user = findUser(userEmail);
        String folder = baseFolder + "/" + user.getUserId();

        Map<?, ?> options = ObjectUtils.asMap(
                "folder", folder,
                "resource_type", "auto",
                "unique_filename", true
        );

        // 3. Upload with retry
        AtomicInteger attempt = new AtomicInteger();
        Map<?, ?> result;
        try {
            result = retryTemplate.execute(() -> {
                int current = attempt.incrementAndGet();
                try {
                    return cloudinary.uploader().upload(bytes, options);
                } catch (Exception e) {
                    log.warn("Cloudinary upload attempt {}/{} failed for '{}': {}",
                            current, MAX_UPLOAD_ATTEMPTS, file.getOriginalFilename(), e.getMessage());
                    throw e;
                }
            });
        } catch (RetryException e) {
            Throwable cause = e.getLastException();

            if (!isRetryable(cause)) {
                // Configuration/request problem on our side - retrying will not help
                log.error("Cloudinary rejected the upload of '{}' (not retried): {}",
                        file.getOriginalFilename(), cause.getMessage());
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "File upload service rejected the request. Please contact support."
                );
            }

            log.error("Cloudinary upload failed after {} attempts for '{}'",
                    attempt.get(), file.getOriginalFilename(), cause);
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "File upload failed after " + attempt.get() + " attempts. Please try again later."
            );
        }

        // 4. Build response
        return FileUploadResponseDto.builder()
                .url(String.valueOf(result.get("secure_url")))
                .publicId(String.valueOf(result.get("public_id")))
                .resourceType(String.valueOf(result.get("resource_type")))
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .build();
    }

    @Override
    public void validateDocUrl(String url, String userEmail) {

        if (!StringUtils.hasText(url)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document URL is required");
        }

        URI uri;
        try {
            uri = new URI(url.trim());
        } catch (URISyntaxException e) {
            throw invalidDocUrl();
        }

        String cloudName = cloudinary.config.cloudName;
        String path = uri.getPath();

        boolean validLocation = "https".equalsIgnoreCase(uri.getScheme())
                && CLOUDINARY_HOST.equalsIgnoreCase(uri.getHost())
                && uri.getPort() == -1
                && uri.getRawQuery() == null
                && uri.getRawFragment() == null
                && StringUtils.hasText(cloudName)
                && path != null
                && !path.contains("..")
                && path.startsWith("/" + cloudName + "/");

        if (!validLocation) {
            throw invalidDocUrl();
        }

        // The file must sit in the current user's own folder, after the "/upload/" segment
        User user = findUser(userEmail);
        int uploadIndex = path.indexOf("/upload/");
        int folderIndex = path.indexOf("/" + baseFolder + "/" + user.getUserId() + "/");

        if (uploadIndex < 0 || folderIndex < uploadIndex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Document URL does not belong to the current user. Upload the file using /api/v1/files/upload"
            );
        }
    }

    // ---------------------------------------------------------------------

    private String validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File size must not exceed 5 MB");
        }

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        extension = extension == null ? "" : extension.toLowerCase(Locale.ROOT);

        Set<String> allowedContentTypes = ALLOWED_TYPES.get(extension);
        if (allowedContentTypes == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPG, JPEG, PNG, WEBP, PDF, DOC and DOCX files are allowed"
            );
        }

        String contentType = file.getContentType() == null
                ? ""
                : file.getContentType().split(";")[0].trim().toLowerCase(Locale.ROOT);

        if (!allowedContentTypes.contains(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Content type '" + contentType + "' does not match the ." + extension + " extension"
            );
        }

        return extension;
    }

    // Checks the first bytes of the file so a renamed file (e.g. .exe -> .pdf) is rejected
    private boolean matchesFileSignature(String extension, byte[] bytes) {
        return switch (extension) {
            case "jpg", "jpeg" -> startsWith(bytes, 0, 0xFF, 0xD8, 0xFF);
            case "png" -> startsWith(bytes, 0, 0x89, 0x50, 0x4E, 0x47);
            case "webp" -> startsWith(bytes, 0, 'R', 'I', 'F', 'F') && startsWith(bytes, 8, 'W', 'E', 'B', 'P');
            case "pdf" -> startsWith(bytes, 0, '%', 'P', 'D', 'F');
            case "doc" -> startsWith(bytes, 0, 0xD0, 0xCF, 0x11, 0xE0);
            case "docx" -> startsWith(bytes, 0, 'P', 'K', 0x03, 0x04);
            default -> false;
        };
    }

    private boolean startsWith(byte[] bytes, int offset, int... signature) {
        if (bytes.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((bytes[offset + i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private void ensureCloudinaryConfigured() {
        if (!StringUtils.hasText(cloudinary.config.cloudName)
                || !StringUtils.hasText(cloudinary.config.apiKey)
                || !StringUtils.hasText(cloudinary.config.apiSecret)) {
            log.error("Cloudinary credentials are missing - set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, CLOUDINARY_API_SECRET");
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "File upload service is not configured"
            );
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private ResponseStatusException invalidDocUrl() {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid document URL. Upload the file using /api/v1/files/upload and use the returned URL"
        );
    }
}
