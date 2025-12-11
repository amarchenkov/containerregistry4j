package io.github.amarchenkov.containerregistry.spec.remote;

import io.github.amarchenkov.containerregistry.core.*;
import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 *
 */
public final class RemoteImage implements Image {

	private final Manifest manifest;

	private final ConfigFile configFile;

	private final Layer[] layers;

	RemoteImage(Manifest manifest, ConfigFile imageConfigFile, @NotNull List<Layer> layers) {
		this.manifest = manifest;
		this.configFile = imageConfigFile;
		this.layers = layers.toArray(Layer[]::new);
	}

	@Override
	public Layer[] getLayers() {
		return layers;
	}

	@Override
	public MediaType getMediaType() {
		return manifest.getMediaType();
	}

	@Override
	public long getSize() {
		return 0;
	}

	@Override
	public Hash getImageId() {
		return manifest.getConfig().getDigest();
	}

	@Override
	public ConfigFile getConfigFile() {
		return configFile;
	}

	@Override
	public Hash getDigest() {
		return null;
	}

	@Override
	public Manifest getManifest() {
		return manifest;
	}

}
