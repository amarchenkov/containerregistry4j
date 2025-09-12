package io.github.amarchenkov.containerregistry.core.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entry of a list recording how this container image was built
 */
@Getter
@Setter
public class HistoryEntry {

	@JsonProperty("author")
	private String author;

	@JsonProperty("created")
	private LocalDateTime created;

	@JsonProperty("created_by")
	private String createdBy;

	@JsonProperty("comment")
	private String comment;

	@JsonProperty("empty_layer")
	private boolean emptyLayer;

}
