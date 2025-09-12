package io.github.amarchenkov.containerregistry.core.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * Submessage of the config file
 */
@Getter
@Setter
public class Config {

	@JsonProperty("AttachStderr")
	private boolean attachStderr;

	@JsonProperty("AttachStdin")
	private boolean attachStdin;

	@JsonProperty("AttachStdout")
	private boolean attachStdout;

	@JsonProperty("Cmd")
	private String[] cmd;

	@JsonProperty("Domainname")
	private String domainName;

	@JsonProperty("Entrypoint")
	private String[] entrypoint;

	@JsonProperty("Env")
	private String[] env;

	@JsonProperty("Healthcheck")
	private HealthConfig healthcheck;

	@JsonProperty("Hostname")
	private String hostname;

	@JsonProperty("Image")
	private String image;

	@JsonProperty("Labels")
	private Map<String, String> labels = new HashMap<>();

	@JsonProperty("OnBuild")
	private String[] onBuild;

	@JsonProperty("OpenStdin")
	private boolean openStdin;

	@JsonProperty("StdinOnce")
	private boolean stdinOnce;

	@JsonProperty("Tty")
	private boolean tty;

	@JsonProperty("User")
	private String user;

	@JsonProperty("Volumes")
	private Map<String, Object> volumes = new HashMap<>();

	@JsonProperty("WorkingDir")
	private String workingDir;

	@JsonProperty("ExposedPorts")
	private Map<String, Object> exposedPorts = new HashMap<>();

	@JsonProperty("ArgsEscaped")
	private boolean argsEscaped;

	@JsonProperty("NetworkDisabled")
	private boolean networkDisabled;

	@JsonProperty("MacAddress")
	private String macAddress;

	@JsonProperty("StopSignal")
	private String stopSignal;

	@JsonProperty("Shell")
	private String[] shell;

}
