package io.github.amarchenkov.containerregistry.spec.tarball;

import io.github.amarchenkov.containerregistry.core.*;
import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;
import lombok.*;

import java.util.Objects;

/**
 * Implementation of image obtained from docker tar archive.
 */
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PACKAGE, force = true)
class TarballImage implements Image {

	private final Hash imageId;

	private final ConfigFile configFile;

	private final long size;

	private final Manifest manifest;

	private final Hash digest;

	private final Layer[] layers;

	@Override
	public Layer[] getLayers() {
		return layers;
	}

	@Override
	public MediaType getMediaType() {
		return MediaType.DOCKER_MANIFEST_SCHEMA_V2;
	}

	@Override
	public long getSize() {
		return this.size;
	}

	@Override
	public Hash getImageId() {
		return imageId;
	}

	@Override
	public ConfigFile getConfigFile() {
		return configFile;
	}

	@Override
	public Hash getDigest() {
		return this.digest;
	}

	@Override
	public Manifest getManifest() {
		return this.manifest;
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof TarballImage that)) {
			return false;
		}
		return Objects.equals(imageId, that.imageId) && Objects.equals(digest, that.digest);
	}

	@Override
	public int hashCode() {
		return Objects.hash(imageId, digest);
	}

	@Override
	public String toString() {
		return "@" + imageId;
	}
}
