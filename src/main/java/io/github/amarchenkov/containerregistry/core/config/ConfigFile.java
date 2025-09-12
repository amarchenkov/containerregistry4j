package io.github.amarchenkov.containerregistry.core.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.amarchenkov.containerregistry.core.Hash;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
public class ConfigFile {

	@JsonProperty("architecture")
	private String architecture;

	@JsonProperty("author")
	private String author;

	@JsonProperty("container")
	private String container;

	@JsonProperty("created")
	private LocalDateTime created;

	@JsonProperty("docker_version")
	private String dockerVersion;

	@JsonProperty("history")
	private HistoryEntry[] history;

	@JsonProperty("os")
	private String os;

	@JsonProperty("rootfs")
	private RootFS rootFS;

	@JsonProperty("config")
	private Config config;

	@JsonProperty("os.version")
	private String osVersion;

	@JsonProperty("variant")
	private String variant;

	@JsonProperty("os.features")
	private String[] osFeatures;


}
