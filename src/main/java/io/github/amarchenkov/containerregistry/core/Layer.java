package io.github.amarchenkov.containerregistry.core;

import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;

import java.io.InputStream;

public interface Layer {

	/**
	 * @return Digest returns the Hash of the compressed layer
	 */
	Hash getDigest();

	/**
	 * @return Command of docker file that creates this layer
	 */
	String getCommand();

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
		ArchiveInputStream<ArchiveEntry> getUncompressed();

	}

}
