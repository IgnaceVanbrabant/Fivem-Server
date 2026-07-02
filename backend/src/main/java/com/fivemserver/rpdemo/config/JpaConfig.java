package com.fivemserver.rpdemo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Enables @CreatedDate / @LastModifiedDate population on entities. */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
