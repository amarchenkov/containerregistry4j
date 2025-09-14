package io.github.amarchenkov.containerregistry.core;

import java.io.InputStream;

public interface Layer {

	/**
	 * @return Digest returns the Hash of the compressed layer
	 */
	Hash getDigest();

	/**
	 * @return DiffID returns the Hash of the uncompressed layer
	 */
	Hash getDiffId();

	/**
	 * @return Size returns the compressed size of the Layer
	 */
	long getSize();

	/**
	 * @return the media type of the Layer
	 */
	MediaType getMediaType();

	interface Reader {

		/**
		 * @return Data stream for the compressed layer contents
		 */
		InputStream getCompressed();

		/**
		 * @return Data stream for the uncompressed layer contents
		 */
		InputStream getUncompressed();

	}

}
