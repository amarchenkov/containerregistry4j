package io.github.amarchenkov.containerregistry.spec.tarball;

import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.Layer;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.core.manifest.Descriptor;
import io.github.amarchenkov.containerregistry.exceptions.ImageReadException;
import lombok.*;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 *
 */
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PACKAGE, force = true)
class TarballLayer implements Layer, Layer.Reader {

	private final Hash digest;

	private final Hash diffId;

	private final long size;

	private final String command;

	private final MediaType mediaType;

	private final Path layerArchiveFile;

	@Override
	public Hash getDigest() {
		return digest;
	}

	@Override
	public String getCommand() {
		return command;
	}

	@Override
	public Hash getDiffId() {
		return diffId;
	}

	@Override
	public long getSize() {
		return size;
	}

	@Override
	public MediaType getMediaType() {
		return mediaType;
	}

	@Override
	public InputStream getCompressed() {
		try {
			if (layerArchiveFile == null) {
				return new ByteArrayInputStream(new byte[0]);
			}
			return Files.newInputStream(layerArchiveFile);
		} catch (IOException e) {
			throw new ImageReadException("Unable to get access to layer archive file", e);
		}
	}

	@Override
	public ArchiveInputStream<ArchiveEntry> getUncompressed() {
		try {
			if (layerArchiveFile == null) {
				return null;
			}
			return new ArchiveStreamFactory().createArchiveInputStream(new BufferedInputStream(Files.newInputStream(layerArchiveFile)));
		} catch (IOException e) {
			throw new ImageReadException("Unable to get access to layer archive file", e);
		}
	}

	Descriptor asDescriptor() {
		final var descriptor = new Descriptor();
		descriptor.setMediaType(mediaType);
		descriptor.setSize(size);
		descriptor.setDigest(digest);
		return descriptor;
	}

}
