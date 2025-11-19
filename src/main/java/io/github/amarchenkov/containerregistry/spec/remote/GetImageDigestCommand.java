package io.github.amarchenkov.containerregistry.spec.remote;

import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.exceptions.InvalidReferenceException;
import io.github.amarchenkov.containerregistry.name.Reference;
import io.github.amarchenkov.containerregistry.name.Registry;
import io.github.amarchenkov.containerregistry.name.Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.text.MessageFormat;

/**
 * Operation to obtain digest of the remote Image.
 */
@Slf4j
@RequiredArgsConstructor
public final class GetImageDigestCommand {

	private static final String DIGEST_HEADER = "Docker-Content-Digest";

	private static final String MANIFEST_URI = "{0}://{1}/v2/{2}/manifests/{3}";

	private final HttpClient httpClient;

	public @NotNull Hash retrieveImageDigest(@NotNull Reference reference, @NotNull AuthInfo authInfo, @NotNull RegistryToken token) {
		Repository repository = reference.getContext();
		Registry registry = repository.getRegistry();

		final String uri = MessageFormat.format(MANIFEST_URI,
				StringUtils.defaultIfBlank(registry.getSchema(), "https"),
				registry.getRegistryName(),
				repository.getShortName(),
				reference.getIdentifier()
		);
		var request = buildRequest(uri, token);

		try {
			return httpClient.execute(request, response -> {
				if (response.containsHeader(DIGEST_HEADER)) {
					String headerValue = response.getLastHeader(DIGEST_HEADER).getValue();
					return Hash.parse(headerValue);
				}
				throw new InvalidReferenceException(MessageFormat.format("Unable for obtain digest for the image {0}", reference));
			});
		} catch (IOException e) {
			throw new InvalidReferenceException(MessageFormat.format("Unable for obtain digest for the image {0}", reference), e);
		}
	}

	private static ClassicHttpRequest buildRequest(String uri, @NotNull RegistryToken token) {
		return ClassicRequestBuilder.head(uri)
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

}
