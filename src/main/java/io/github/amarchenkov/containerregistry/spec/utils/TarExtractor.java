package io.github.amarchenkov.containerregistry.spec.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.HashSet;
import java.util.Set;

/**
 * Util class to extract {@code *.tar} archive files.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TarExtractor {

	/**
	 * Extract tar archive to a given folder
	 *
	 * @param tarPath         File path for TAR archive
	 * @param destinationPath Path to folder files will be extracted
	 * @return Path to folder that contains extracted files
	 * @throws IOException In case of any file system operations failures
	 */
	@NotNull
	public static Path extractToFolder(@NotNull Path tarPath, @NotNull Path destinationPath) throws IOException {
		try (ArchiveInputStream<? extends ArchiveEntry> i = createInputStream(tarPath)) {

			ArchiveEntry entry;
			while ((entry = i.getNextEntry()) != null) {
				if (!i.canReadEntryData(entry)) {
					continue;
				}
				Path outputFile = destinationPath.resolve(entry.getName());

				if (entry.isDirectory()) {
					if (!Files.exists(outputFile) && !Files.isDirectory(outputFile)) {
						Files.createDirectory(outputFile);
					}
				} else {
					final Path parentPath = outputFile.getParent();
					if (!Files.exists(parentPath)) {
						Files.createDirectory(parentPath);
					}
					Files.copy(i, outputFile, StandardCopyOption.REPLACE_EXISTING);
					applyPermissions(entry, outputFile);
				}
			}

			return destinationPath;
		}
	}

	private static void applyPermissions(ArchiveEntry entry, Path filePath) {
		try {
			if (Files.getFileStore(filePath).supportsFileAttributeView("posix") && entry instanceof TarArchiveEntry tarEntry) {
				int mode = tarEntry.getMode();
				if (mode > 0) {
					Set<PosixFilePermission> permissions = convertModeToPermissions(mode);
					Files.setPosixFilePermissions(filePath, permissions);
				}
			}
		} catch (IOException e) {
			log.warn("Permissions from archive entry {} was not applied to file {}", entry.getName(), filePath, e);
		}
	}

	@NotNull
	private static Set<PosixFilePermission> convertModeToPermissions(int mode) {
		final Set<PosixFilePermission> permissions = new HashSet<>();

		setOwnerPermissions(mode, permissions);
		setGroupPermissions(mode, permissions);
		setOtherPermissions(mode, permissions);

		return permissions;
	}

	private static void setOtherPermissions(int mode, Set<PosixFilePermission> permissions) {
		if ((mode & 4) > 0) {
			permissions.add(PosixFilePermission.OTHERS_READ);
		}
		if ((mode & 2) > 0) {
			permissions.add(PosixFilePermission.OTHERS_WRITE);
		}
		if ((mode & 1) > 0) {
			permissions.add(PosixFilePermission.OTHERS_EXECUTE);
		}
	}

	private static void setGroupPermissions(int mode, Set<PosixFilePermission> permissions) {
		if ((mode & 32) > 0) {
			permissions.add(PosixFilePermission.GROUP_READ);
		}
		if ((mode & 16) > 0) {
			permissions.add(PosixFilePermission.GROUP_WRITE);
		}
		if ((mode & 8) > 0) {
			permissions.add(PosixFilePermission.GROUP_EXECUTE);
		}
	}

	private static void setOwnerPermissions(int mode, Set<PosixFilePermission> permissions) {
		if ((mode & 256) > 0) {
			permissions.add(PosixFilePermission.OWNER_READ);
		}
		if ((mode & 128) > 0) {
			permissions.add(PosixFilePermission.OWNER_WRITE);
		}
		if ((mode & 64) > 0) {
			permissions.add(PosixFilePermission.OWNER_EXECUTE);
		}
	}

	private static ArchiveInputStream<? extends ArchiveEntry> createInputStream(@NotNull Path tarballImagePath) throws IOException {
		return new ArchiveStreamFactory().createArchiveInputStream(new BufferedInputStream(Files.newInputStream(tarballImagePath)));
	}

}
