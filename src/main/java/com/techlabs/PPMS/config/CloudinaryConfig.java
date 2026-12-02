package com.techlabs.PPMS.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Slf4j
@Configuration
public class CloudinaryConfig {

    @Bean
    Cloudinary cloudinary(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret) {

        // Strip spaces and surrounding quotes - a stray character breaks the upload signature
        cloudName = clean(cloudName);
        apiKey = clean(apiKey);
        apiSecret = clean(apiSecret);

        if (!StringUtils.hasText(cloudName) || !StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
            log.warn("Cloudinary credentials are not set (CLOUDINARY_CLOUD_NAME / CLOUDINARY_API_KEY / "
                    + "CLOUDINARY_API_SECRET). File uploads will fail until they are configured.");
        } else {
            // Never log the secret itself - only enough to spot a wrong/stale value
            log.info("Cloudinary configured: cloud={}, apiKey=...{}, secretLength={}",
                    cloudName, apiKey.substring(Math.max(0, apiKey.length() - 4)), apiSecret.length());
        }

        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() >= 2
                && ((trimmed.startsWith("\"") && trimmed.endsWith("\""))
                || (trimmed.startsWith("'") && trimmed.endsWith("'")))) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        return trimmed;
    }
}
