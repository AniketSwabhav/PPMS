package com.techlabs.PPMS.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Enables @Async so slow work (like sending emails) runs in the background
 * and does not delay the API response.
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
