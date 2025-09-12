package io.github.amarchenkov.containerregistry.core.manifest;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.amarchenkov.containerregistry.core.MediaType;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class IndexManifest {

	@JsonProperty("schemaVersion")
	private long schemaVersion;

	@JsonProperty("mediaType")
	private MediaType mediaType;

	@JsonProperty("annotations")
	private Map<String, String> annotations = new HashMap<>();

	@JsonProperty("manifests")
	private List<Descriptor> manifests;

	@JsonProperty("subject")
	private Descriptor subject;

}
