package io.github.amarchenkov.containerregistry.core;

import io.github.amarchenkov.containerregistry.core.manifest.IndexManifest;

public interface ImageIndex {

	/**
	 * @return MediaType of this image's manifest
	 */
	MediaType getMediaType();

	/**
	 * @return sha256 of this index's manifest
	 */
	Hash getDigest();

	/**
	 * @return size of the manifest
	 */
	long getSize();

	/**
	 * @return image index's manifest object
	 */
	IndexManifest getIndexManifest();

	/**
	 * @return serialized bytes of IndexManifest
	 */
	byte[] getRawManifest();

	// Image returns a v1.Image that this ImageIndex references.
//	Image(Hash) (Image,error)

	// ImageIndex returns a v1.ImageIndex that this ImageIndex references.
//	ImageIndex(Hash) (ImageIndex,error)

}
