package com.springboot.starter.shared.audit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import com.springboot.starter.shared.security.SecurityAuditorAware;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditConfiguration {

	@Bean
	public AuditorAware<String> auditorAware() {
		return new SecurityAuditorAware();
	}

}
