package com.springboot.starter.auth.config;

import java.time.Duration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import lombok.Getter;
import lombok.Setter;

@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
@Getter
@Setter
public class JwtProperties {

	@NotBlank
	private String issuer;

	@NotBlank
	private String secret;

	@NotNull
	private Duration accessTokenTtl;

	@NotNull
	private Duration refreshTokenTtl;

}
