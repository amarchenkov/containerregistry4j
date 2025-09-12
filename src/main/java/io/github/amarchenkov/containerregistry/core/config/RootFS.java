package io.github.amarchenkov.containerregistry.core.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.amarchenkov.containerregistry.core.Hash;
import lombok.Getter;
import lombok.Setter;

/**
 * Holds the ordered list of file system deltas that comprise the container image's root filesystem
 */
@Getter
@Setter
public class RootFS {

	@JsonProperty("type")
	private String type;

	@JsonProperty("diff_ids")
	private Hash[] diffIDs;

}
