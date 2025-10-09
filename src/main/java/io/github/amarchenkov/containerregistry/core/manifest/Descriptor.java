package io.github.amarchenkov.containerregistry.core.manifest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.core.Platform;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Descriptor {

	@JsonProperty("mediaType")
	private MediaType mediaType;

	@JsonProperty("size")
	private long size;

	@JsonProperty("digest")
	private Hash digest;

	@JsonProperty("data")
	private byte[] data;

	@JsonProperty("urls")
	private List<String> urls = new ArrayList<>();

	@JsonProperty("annotations")
	private Map<String, String> annotations = new HashMap<>();

	@JsonProperty("platform")
	private Platform platform;

	@JsonProperty("artifactType")
	private String artifactType;

}
