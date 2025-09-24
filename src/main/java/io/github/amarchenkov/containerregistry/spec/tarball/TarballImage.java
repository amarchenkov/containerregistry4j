package io.github.amarchenkov.containerregistry.spec.tarball;

import io.github.amarchenkov.containerregistry.core.*;
import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;

/**
 *
 */
class TarballImage implements Image {

	@Override
	public Layer[] getLayers() {
		return new Layer[0];
	}

	@Override
	public MediaType getMediaType() {
		return MediaType.DOCKER_MANIFEST_SCHEMA_V2;
	}

	@Override
	public long getSize() {
		return 0;
	}

	@Override
	public Hash getConfigName() {
		return null;
	}

	@Override
	public ConfigFile getConfigFile() {
		return null;
	}

	@Override
	public Hash getDigest() {
		return null;
	}

	@Override
	public Manifest getManifest() {
		return null;
	}

}
