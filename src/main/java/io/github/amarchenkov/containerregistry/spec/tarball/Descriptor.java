package io.github.amarchenkov.containerregistry.spec.tarball;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.amarchenkov.containerregistry.name.Tag;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Describes descriptor element from <code>manifest.json</code> list file.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Descriptor {

	/**
	 * Path to image config file
	 */
	@JsonProperty("Config")
	private String config;

	/**
	 * List of tags
	 */
	@JsonProperty("RepoTags")
	private List<Tag> tags = new ArrayList<>();

	/**
	 * List of paths to layers blobs
	 */
	@JsonProperty("Layers")
	private List<String> layers = new ArrayList<>();

}
