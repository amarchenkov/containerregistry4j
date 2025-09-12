package io.github.amarchenkov.containerregistry.core;

import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;

/**
 * Interface for interacting with an OCI image
 */
public interface Image {

	/**
	 * @return returns the ordered collection of filesystem layers that comprise this image
	 */
	Layer[] getLayers();

	/**
	 * @return MediaType of this image's manifest.
	 */
	MediaType getMediaType();

	/**
	 * @return Size returns the size of the manifest.
	 */
	long getSize();

	/**
	 * the Image ID
	 *
	 * @return the hash of the image's config file
	 */
	Hash getConfigName();

	/**
	 * @return image's config file
	 */
	ConfigFile getConfigFile();

	/**
	 * @return the sha256 of this image's manifest
	 */
	Hash getDigest();

	/**
	 * @return image's Manifest object
	 */
	Manifest getManifest();

	/**
	 * looking it up by "digest"
	 *
	 * @param digest the compressed hash
	 * @return a Layer for interacting with a particular layer
	 */
	Layer getLayerByDigest(Hash digest);

	/**
	 * an analog to LayerByDigest looking up by "diff id"
	 *
	 * @param diffId the uncompressed hash
	 * @return returns a Layer for interacting with a particular layer
	 */
	Layer getLayerByDiffId(Hash diffId);

}
