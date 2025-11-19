package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.core.Platform;
import io.github.amarchenkov.containerregistry.core.manifest.Descriptor;
import io.github.amarchenkov.containerregistry.core.manifest.IndexManifest;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;
import io.github.amarchenkov.containerregistry.exceptions.ManifestNotFoundException;
import io.github.amarchenkov.containerregistry.name.Reference;
import io.github.amarchenkov.containerregistry.name.Registry;
import io.github.amarchenkov.containerregistry.name.Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.text.MessageFormat;

/**
 *
 */
@Slf4j
@RequiredArgsConstructor
public final class GetImageManifestCommand {

	private static final String MANIFEST_URI = "{0}://{1}/v2/{2}/manifests/{3}";

	private final HttpClient client;

	private final ObjectMapper mapper;

	public Manifest retrieveManifest(@NotNull Reference reference, @NotNull RegistryToken token, @NotNull Hash imageDigest) {
		return retrieveManifest(reference, token, imageDigest, Platform.LINUX_AMD64);
	}

	public Manifest retrieveManifest(@NotNull Reference reference, @NotNull RegistryToken token,
									 @NotNull Hash imageDigest, @NotNull Platform targetPlatform) {
		Repository repository = reference.getContext();
		Registry registry = repository.getRegistry();

		final String uri = MessageFormat.format(MANIFEST_URI,
				StringUtils.defaultIfBlank(registry.getSchema(), "https"),
				registry.getRegistryName(),
				repository.getShortName(),
				imageDigest
		);

		try {
			var request = buildRequest(uri, token);
			return client.execute(request, response -> {
				if (containsUnknownContentType(response)) {
					throw new ClientProtocolException(MessageFormat.format("Content type is not set for manifest {0}", imageDigest));
				}
				Header contentTypeHeader = response.getLastHeader(HttpHeaders.CONTENT_TYPE);

				if (isIndexManifestResponse(contentTypeHeader)) {
					log.info("Found multiplatform manifest. Searching for linux/amd64 manifest");

					IndexManifest indexManifest = mapper.readValue(EntityUtils.toString(response.getEntity()), IndexManifest.class);
					Hash platformImageDigest = findManifestByTargetPlatform(targetPlatform, indexManifest);

					return retrieveManifest(reference, token, platformImageDigest, targetPlatform);
				} else if (isManifestResponse(contentTypeHeader)) {
					return mapper.readValue(EntityUtils.toString(response.getEntity()), Manifest.class);
				}

				throw new ClientProtocolException("Unknown content type - " + contentTypeHeader.getValue());
			});
		} catch (IOException e) {
			var message = MessageFormat.format("Cannot get manifest with ID {0} for image {1}", imageDigest, reference);
			throw new ManifestNotFoundException(message, e);
		}
	}

	private static ClassicHttpRequest buildRequest(String uri, @NotNull RegistryToken token) {
		return ClassicRequestBuilder.get(uri)
				.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token.token())
				.addHeader(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.getMimeType())
				.addHeader(HttpHeaders.ACCEPT, MediaType.DOCKER_MANIFEST_SCHEMA_V2.getValue())
				.addHeader(HttpHeaders.ACCEPT, MediaType.DOCKER_MANIFEST_LIST.getValue())
				.addHeader(HttpHeaders.ACCEPT, MediaType.OCI_MANIFEST_SCHEMA_V1.getValue())
				.addHeader(HttpHeaders.ACCEPT, MediaType.OCI_IMAGE_INDEX.getValue())
				.addHeader(HttpHeaders.ACCEPT_ENCODING, "gzip")
				.addHeader(HttpHeaders.CONNECTION, "close")
				.build();
	}

	private static boolean containsUnknownContentType(@NotNull ClassicHttpResponse response) {
		return !response.containsHeader(HttpHeaders.CONTENT_TYPE);
	}

	private static boolean isIndexManifestResponse(@NotNull Header contentTypeHeader) {
		return MediaType.DOCKER_MANIFEST_LIST.getValue().equalsIgnoreCase(contentTypeHeader.getValue())
			   || MediaType.OCI_IMAGE_INDEX.getValue().equalsIgnoreCase(contentTypeHeader.getValue());
	}

	private static Hash findManifestByTargetPlatform(Platform targetPlatform, @NotNull IndexManifest indexManifest) {
		return indexManifest.getManifests().stream()
				.filter(m -> targetPlatform.satisfies(m.getPlatform()))
				.findFirst()
				.map(Descriptor::getDigest)
				.orElseThrow(() -> new ManifestNotFoundException(MessageFormat.format("Cannot find manifest for {0}", targetPlatform)));
	}

	private static boolean isManifestResponse(@NotNull Header contentTypeHeader) {
		return MediaType.DOCKER_MANIFEST_SCHEMA_V2.getValue().equalsIgnoreCase(contentTypeHeader.getValue())
			   || MediaType.OCI_MANIFEST_SCHEMA_V1.getValue().equalsIgnoreCase(contentTypeHeader.getValue());
	}

}
