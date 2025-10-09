package io.github.amarchenkov.containerregistry.core;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import org.apache.commons.lang3.Strings;

import java.util.stream.Stream;

/**
 * List of the supported mime types an element of an image may have
 */
@Getter
public enum MediaType {

	OCI_CONTENT_DESCRIPTOR("application/vnd.oci.descriptor.v1+json"),
	OCI_IMAGE_INDEX("application/vnd.oci.image.index.v1+json"),
	OCI_MANIFEST_SCHEMA_V1("application/vnd.oci.image.manifest.v1+json"),
	OCI_CONFIG_JSON("application/vnd.oci.image.config.v1+json"),
	OCI_LAYER("application/vnd.oci.image.layer.v1.tar+gzip"),
	OCI_LAYER_ZSTD("application/vnd.oci.image.layer.v1.tar+zstd"),
	OCI_RESTRICTED_LAYER("application/vnd.oci.image.layer.nondistributable.v1.tar+gzip"),
	OCI_UNCOMPRESSED_LAYER("application/vnd.oci.image.layer.v1.tar"),
	OCI_UNCOMPRESSED_RESTRICTED_LAYER("application/vnd.oci.image.layer.nondistributable.v1.tar"),

	DOCKER_MANIFEST_SCHEMA_V1("application/vnd.docker.distribution.manifest.v1+json"),
	DOCKER_MANIFEST_SCHEMA_V1_SIGNED("application/vnd.docker.distribution.manifest.v1+json"),
	DOCKER_MANIFEST_SCHEMA_V2("application/vnd.docker.distribution.manifest.v2+json"),
	DOCKER_MANIFEST_LIST("application/vnd.docker.distribution.manifest.list.v2+json"),
	DOCKER_LAYER("application/vnd.docker.image.rootfs.diff.tar.gzip"),
	DOCKER_CONFIG_JSON("application/vnd.docker.container.image.v1+json"),
	DOCKER_PLUGIN_CONFIG("application/vnd.docker.plugin.v1+json"),
	DOCKER_FOREIGN_LAYER("application/vnd.docker.image.rootfs.foreign.diff.tar.gzip"),
	DOCKER_UNCOMPRESSED_LAYER("application/vnd.docker.image.rootfs.diff.tar");

	private final String value;

	MediaType(String value) {
		this.value = value;
	}

	@JsonCreator
	public static MediaType fromString(String mediaTypeString) {
		if (mediaTypeString == null) {
			return null;
		}

		for (MediaType mediaType : MediaType.values()) {
			if (Strings.CS.equals(mediaType.value, mediaTypeString)) {
				return mediaType;
			}
		}

		throw new IllegalArgumentException("Unknown media type: " + mediaTypeString);
	}

	public boolean isDistribute() {
		return Stream.of(DOCKER_FOREIGN_LAYER, OCI_RESTRICTED_LAYER, OCI_UNCOMPRESSED_RESTRICTED_LAYER)
				.anyMatch(mediaType -> mediaType == this);
	}

	public boolean isImage() {
		return Stream.of(OCI_MANIFEST_SCHEMA_V1, DOCKER_MANIFEST_SCHEMA_V2)
				.anyMatch(mediaType -> mediaType == this);
	}

	public boolean isIndex() {
		return Stream.of(OCI_IMAGE_INDEX, DOCKER_MANIFEST_LIST)
				.anyMatch(mediaType -> mediaType == this);
	}

	public boolean isConfig() {
		return Stream.of(OCI_CONFIG_JSON, DOCKER_CONFIG_JSON)
				.anyMatch(mediaType -> mediaType == this);
	}

	public boolean isSchemaV1() {
		return Stream.of(DOCKER_MANIFEST_SCHEMA_V1, DOCKER_MANIFEST_SCHEMA_V1_SIGNED)
				.anyMatch(mediaType -> mediaType == this);
	}

	public boolean isLayer() {
		return Stream.of(DOCKER_LAYER, DOCKER_UNCOMPRESSED_LAYER, OCI_LAYER, OCI_LAYER_ZSTD, OCI_UNCOMPRESSED_LAYER,
						DOCKER_FOREIGN_LAYER, OCI_RESTRICTED_LAYER, OCI_UNCOMPRESSED_RESTRICTED_LAYER)
				.anyMatch(mediaType -> mediaType == this);
	}

}
