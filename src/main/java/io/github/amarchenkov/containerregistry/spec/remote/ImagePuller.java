package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.core.*;
import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.core.config.HistoryEntry;
import io.github.amarchenkov.containerregistry.core.manifest.Descriptor;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;
import io.github.amarchenkov.containerregistry.exceptions.BlobFetchException;
import io.github.amarchenkov.containerregistry.name.Reference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Triple;
import org.apache.hc.client5.http.classic.HttpClient;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

/**
 * Component that pulls given container image.
 */
@Slf4j
public final class ImagePuller {

	private final GetTokenCommand tokenCommand;

	private final GetImageDigestCommand digestCommand;

	private final GetImageManifestCommand manifestCommand;

	private final GetImageConfigCommand imageConfigCommand;

	private final DownloadLayerCommand downloadLayerCommand;

	private final ExecutorService threadPool;

	public ImagePuller(HttpClient client, ObjectMapper mapper) {
		this.tokenCommand = new GetTokenCommand(client, mapper);
		this.digestCommand = new GetImageDigestCommand(client);
		this.manifestCommand = new GetImageManifestCommand(client, mapper);
		this.imageConfigCommand = new GetImageConfigCommand(client, mapper);
		this.downloadLayerCommand = new DownloadLayerCommand(client);
		this.threadPool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
	}

	/**
	 * @see ImagePuller#pull(Reference, AuthInfo, Platform, Path)
	 */
	public @NotNull Image pull(@NotNull Reference reference, @NotNull AuthInfo authInfo) {
		try {
			Path targetPath = Files.createTempDirectory("containerregistry4j");
			return pull(reference, authInfo, Platform.determine(), targetPath);
		} catch (IOException e) {
			throw new IllegalStateException("temporary [targetPath] creation failed", e);
		}
	}

	/**
	 * @see ImagePuller#pull(Reference, AuthInfo, Platform, Path)
	 */
	@Contract("_, _, _ -> new")
	public @NotNull Image pull(@NotNull Reference reference, @NotNull AuthInfo authInfo, @NotNull Path targetPath) {
		return pull(reference, authInfo, Platform.determine(), targetPath);
	}

	/**
	 * To pull - download image in target folder. And return abstraction with image info.
	 *
	 * @param reference  Tag or Digest of the image
	 * @param authInfo   Authentication info
	 * @param platform   target OS and CPU architecture
	 * @param targetPath Root path to download image content
	 * @return Remote image abstraction
	 */
	@NotNull
	@Contract("_, _, _, _ -> new")
	public Image pull(@NotNull Reference reference, @NotNull AuthInfo authInfo, @NotNull Platform platform, @NotNull Path targetPath) {
		if (Files.notExists(targetPath) || !Files.isDirectory(targetPath)) {
			throw new IllegalArgumentException("[targetPath] must exist and be a directory");
		}

		RegistryToken token = tokenCommand.retrieveRepositoryToken(reference, authInfo);
		Hash imageDigest = digestCommand.retrieveImageDigest(reference, authInfo, token);
		Manifest manifest = manifestCommand.retrieveManifest(reference, token, imageDigest, platform);
		ConfigFile imageConfig = imageConfigCommand.retrieveImageConfig(reference, token, manifest.getConfig().getDigest());
		List<Layer> layers = getLayers(reference, targetPath, token, groupByDigest(imageConfig, manifest), manifest.getLayers());

		return new RemoteImage(manifest, imageConfig, layers);
	}

	private List<Layer> getLayers(Reference reference, Path targetPath, RegistryToken token,
								  Map<Hash, Triple<Descriptor, HistoryEntry, Hash>> groupedInfo, List<Descriptor> layerDescriptors) {
		List<CompletableFuture<Layer>> gettingLayersResult = layerDescriptors.stream().map(Descriptor::getDigest)
				.distinct()
				.map(digest -> CompletableFuture.supplyAsync(() -> downloadLayer(reference, targetPath, digest, token), threadPool)
						.thenApply(path -> createLayer(path, digest, groupedInfo)))
				.toList();

		return CompletableFuture.allOf(gettingLayersResult.toArray(new CompletableFuture[0]))
				.thenApply(ignore -> gettingLayersResult.stream()
						.map(CompletableFuture::join)
						.toList())
				.join();
	}

	@NotNull
	private Path downloadLayer(@NotNull Reference reference, @NotNull Path targetPath, Hash diffId, RegistryToken token) {
		try {
			return downloadLayerCommand.retrieveLayer(reference, token, diffId, targetPath);
		} catch (BlobFetchException e) {
			throw new CompletionException(e);
		}
	}

	@NotNull
	private Layer createLayer(@NotNull Path layerTar, Hash digest, @NotNull Map<Hash, Triple<Descriptor, HistoryEntry, Hash>> groupedInfo) {
		Triple<Descriptor, HistoryEntry, Hash> layerInfo = groupedInfo.get(digest);

		return RemoteLayer.builder()
				.layerArchiveFile(layerTar)
				.command(layerInfo.getMiddle().getCreatedBy())
				.mediaType(layerInfo.getLeft().getMediaType())
				.digest(layerInfo.getLeft().getDigest())
				.diffId(layerInfo.getRight())
				.size(layerInfo.getLeft().getSize())
				.build();
	}

	@NotNull
	private Map<Hash, Triple<Descriptor, HistoryEntry, Hash>> groupByDigest(@NotNull ConfigFile imageConfig, @NotNull Manifest manifest) {
		Map<Hash, Triple<Descriptor, HistoryEntry, Hash>> groupedByDiffId = new HashMap<>();

		Hash[] diffIDs = imageConfig.getRootFS().getDiffIDs();
		HistoryEntry[] historyList = imageConfig.getHistoryOfNotEmptyLayers();
		List<Descriptor> layers = manifest.getLayers();

		for (int i = 0; i < layers.size(); i++) {
			Hash key = layers.get(i).getDigest();
			groupedByDiffId.put(key, Triple.of(layers.get(i), historyList[i], diffIDs[i]));
		}

		return groupedByDiffId;
	}

}
