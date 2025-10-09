package io.github.amarchenkov.containerregistry.core.manifest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.amarchenkov.containerregistry.core.MediaType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Manifest {

	@JsonProperty("schemaVersion")
	private long schemaVersion;

	@JsonProperty("mediaType")
	private MediaType mediaType;

	@JsonProperty("config")
	private Descriptor config;

	@JsonProperty("layers")
	private List<Descriptor> layers;

	@JsonProperty("annotations")
	private Map<String, String> annotations;

	@JsonProperty("subject")
	private Object subject;

}
