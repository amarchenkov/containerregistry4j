package io.github.amarchenkov.containerregistry.spec.tarball;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.core.config.HistoryEntry;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;
import io.github.amarchenkov.containerregistry.exceptions.ImageReadException;
import io.github.amarchenkov.containerregistry.name.Tag;
import io.github.amarchenkov.containerregistry.spec.utils.TarExtractor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.Strings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Arrays;

/**
 * Read container image data from tarball file from <code>docker save -o ..</code> command.
 */
@Slf4j
@RequiredArgsConstructor
public final class DockerImageReader {

	private static final String TMP_DIR_PREFIX = "tmp-tar-image";

	private static final String MANIFEST_FILE_NAME = "manifest.json";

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
			try {
				final Path extractedArchivePath = TarExtractor.extractToFolder(tarballImagePath, Files.createTempDirectory(TMP_DIR_PREFIX));

				final Descriptor imageDescriptor = parseDescriptor(Files.readAllBytes(extractedArchivePath.resolve(MANIFEST_FILE_NAME)), tag);

				final String configFileName = imageDescriptor.getConfig();
				byte[] rawConfigFile = Files.readAllBytes(extractedArchivePath.resolve(configFileName));
				final ConfigFile configFile = mapper.readValue(rawConfigFile, ConfigFile.class);
				final Hash imageId = Hash.parse(Strings.CI.replaceOnce(configFileName, "blobs/sha256/", "sha256:"));

				final TarballLayer[] layers = getLayers(configFile, imageDescriptor, extractedArchivePath);

				final Manifest manifest = createManifest(layers, rawConfigFile.length, imageId);
				byte[] rawManifest = mapper.writeValueAsBytes(manifest);

				return TarballImage.builder()
						.imageId(imageId)
						.digest(Hash.sha256(new ByteArrayInputStream(rawManifest)))
						.size(rawManifest.length)
						.layers(layers)
						.configFile(configFile)
						.manifest(manifest)
						.build();
			} catch (IOException e) {
				throw new ImageReadException(MessageFormat.format("Failed to read image from {0} archive", tarballImagePath), e);
			}
		}
		throw new ImageReadException(MessageFormat.format("{0}: invalid path to tarball image file. Must exist and be a file.", tarballImagePath));
	}

	private TarballLayer @NotNull [] getLayers(@NotNull ConfigFile configFile, @NotNull Descriptor imageDescriptor, @NotNull Path extractedArchivePath) {
		if (configFile.getRootFS() != null) {
			Hash[] diffIDs = configFile.getRootFS().getDiffIDs();
			TarballLayer[] layers = new TarballLayer[diffIDs.length];
			HistoryEntry[] history = configFile.getHistoryOfNotEmptyLayers();

			for (int i = 0; i < diffIDs.length; i++) {
				final Hash diffID = diffIDs[i];
				final Descriptor.LayerSource layerSource = imageDescriptor.getLayerSources().get(diffID.toString());

				layers[i] = TarballLayer.builder()
						.diffId(diffID)
						.digest(diffID)
						.command(history[i].getCreatedBy())
						.size(layerSource.getSize())
						.layerArchiveFile(extractedArchivePath.resolve(imageDescriptor.getLayers().get(i)))
						.mediaType(ObjectUtils.getIfNull(layerSource.getMediaType(), MediaType.DOCKER_LAYER))
						.build();
			}

			return layers;
		}
		return new TarballLayer[0];
	}

	private @NotNull Descriptor parseDescriptor(byte[] rawManifest, @Nullable Tag tag) throws IOException {
		Descriptor[] descriptors = mapper.readValue(rawManifest, Descriptor[].class);

		if (tag == null) {
			if (descriptors.length == 0) {
				throw new ImageReadException("At least one descriptor must exist in tarball image manifest");
			}
			return descriptors[0];
		}

		for (Descriptor descriptor : descriptors) {
			for (Tag descriptorTag : descriptor.getTags()) {
				if (descriptorTag.getName().equals(tag.getName())) {
					return descriptor;
				}
			}
		}

		throw new ImageReadException(MessageFormat.format("Tag {0} not found in tarball image manifest", tag));
	}

	private @NotNull Manifest createManifest(TarballLayer[] layers, long configFileSize, Hash configFileDigest) {
		final var config = new io.github.amarchenkov.containerregistry.core.manifest.Descriptor();
		config.setMediaType(MediaType.DOCKER_CONFIG_JSON);
		config.setSize(configFileSize);
		config.setDigest(configFileDigest);

		final var manifest = new Manifest();
		manifest.setSchemaVersion(2L);
		manifest.setMediaType(MediaType.DOCKER_MANIFEST_SCHEMA_V2);
		manifest.setConfig(config);
		manifest.setLayers(Arrays.stream(layers).map(TarballLayer::asDescriptor).toList());
		return manifest;
	}

}
