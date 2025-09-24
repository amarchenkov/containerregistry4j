package io.github.amarchenkov.containerregistry.spec.tarball;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.exceptions.ImageReadException;
import io.github.amarchenkov.containerregistry.name.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;

/**
 * Read container image data from tarball file from <code>docker save -o ..</code> command.
 */
@Slf4j
@RequiredArgsConstructor
public class ImageReader {

	private final ObjectMapper mapper;

	/**
	 * Read image archive that is result of <code>docker save -o ...</code> command.
	 *
	 * @param tarballImagePath path to image archive
	 * @return image data read from archive
	 */
	@NotNull
	public Image readImageFromPath(@NotNull Path tarballImagePath, @Nullable Tag tag) {
		if (Files.exists(tarballImagePath) && !Files.isDirectory(tarballImagePath)) {
			try (ArchiveInputStream<? extends ArchiveEntry> i = createInputStream(tarballImagePath)) {

				ArchiveEntry entry;
				while ((entry = i.getNextEntry()) != null) {
					if (!i.canReadEntryData(entry)) {
						continue;
					}
					if (isDescriptorsFile(entry)) {
						final Descriptor[] descriptors = mapper.readValue(i, Descriptor[].class);
					}
					log.info("{}: {}, {}", entry.getName(), entry.getSize(), entry.isDirectory());
				}

			} catch (IOException e) {
				throw new ImageReadException("Error reading archive", e);
			}
		}
		throw new ImageReadException(MessageFormat.format("{0}: invalid path to tarball image file. Must exist and be a file.", tarballImagePath));
	}

	private static ArchiveInputStream<? extends ArchiveEntry> createInputStream(@NotNull Path tarballImagePath) throws IOException {
		return new ArchiveStreamFactory().createArchiveInputStream(new BufferedInputStream(Files.newInputStream(tarballImagePath)));
	}

	private static boolean isDescriptorsFile(@NotNull ArchiveEntry entry) {
		return !entry.isDirectory() && "manifest.json".equals(entry.getName());
	}

}
