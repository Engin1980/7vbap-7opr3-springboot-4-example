package cz.osu.prf.kip.springboot7opr3demo.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Enables @Async (used for sending e-mails without blocking the request). */
@Configuration
@EnableAsync
public class AsyncConfig {
}
