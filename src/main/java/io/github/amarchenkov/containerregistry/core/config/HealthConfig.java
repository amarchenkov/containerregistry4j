package io.github.amarchenkov.containerregistry.core.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration settings for the HEALTHCHECK feature
 */
@Getter
@Setter
public class HealthConfig {

	@JsonProperty("Test")
	private List<String> test = new ArrayList<>();

	@JsonProperty("Interval")
	private long interval;

	@JsonProperty("Timeout")
	private long timeout;

	@JsonProperty("StartPeriod")
	private long startPeriod;

	@JsonProperty("Retries")
	private int retries;

}
