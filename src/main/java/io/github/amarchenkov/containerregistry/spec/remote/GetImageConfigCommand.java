package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.core.config.ConfigFile;
import io.github.amarchenkov.containerregistry.exceptions.ImageConfigException;
import io.github.amarchenkov.containerregistry.name.Reference;
import io.github.amarchenkov.containerregistry.name.Registry;
import io.github.amarchenkov.containerregistry.name.Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.text.MessageFormat;

/**
 * Command to get image config file content.
 */
@Slf4j
@RequiredArgsConstructor
public final class GetImageConfigCommand {

	private static final String BLOB_URL_TEMPLATE = "{0}://{1}/v2/{2}/blobs/{3}";

	private final HttpClient client;

	private final ObjectMapper mapper;

	public ConfigFile retrieveImageConfig(@NotNull Reference reference, @NotNull RegistryToken token, @NotNull Hash blobId) {
		Repository repository = reference.getContext();
		Registry registry = repository.getRegistry();
		String uri = MessageFormat.format(BLOB_URL_TEMPLATE,
				StringUtils.defaultIfBlank(registry.getSchema(), "https"),
				registry.getRegistryName(),
				repository.getShortName(),
				blobId
		);

		try {
			var request = buildRequest(uri, token.token());
			return client.execute(request, response -> {
				if (isSuccessCode(response.getCode())) {
					return mapper.readValue(response.getEntity().getContent(), ConfigFile.class);
				} else if (isRedirectCode(response.getCode())) {
					return retrieveFromNewLocation(response);
				}
				throw new ClientProtocolException("Unexpected response status: " + response.getCode());
			});
		} catch (IOException e) {
			throw new ImageConfigException(
					MessageFormat.format("Got an error on downloading image config {1} of image {0}", reference, blobId), e
			);
		}
	}

	private ConfigFile retrieveFromNewLocation(@NotNull ClassicHttpResponse redirectResponse) throws IOException {
		if (!redirectResponse.containsHeader(HttpHeaders.LOCATION)) {
			throw new IllegalStateException("New location has to be set for redirect response");
		}
		var request = new HttpGet(redirectResponse.getFirstHeader(HttpHeaders.LOCATION).getValue());
		return client.execute(request, response -> mapper.readValue(response.getEntity().getContent(), ConfigFile.class));
	}

	private boolean isRedirectCode(int httpStatusCode) {
		return httpStatusCode >= HttpStatus.SC_MULTIPLE_CHOICES && httpStatusCode < HttpStatus.SC_BAD_REQUEST;
	}

	private @NotNull ClassicHttpRequest buildRequest(String uri, @NotNull String token) {
		return ClassicRequestBuilder.get(uri)
				.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.addHeader(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.getMimeType())
				.addHeader(HttpHeaders.ACCEPT, MediaType.DOCKER_MANIFEST_SCHEMA_V2.getValue())
				.addHeader(HttpHeaders.ACCEPT, MediaType.DOCKER_MANIFEST_LIST.getValue())
				.addHeader(HttpHeaders.ACCEPT, MediaType.OCI_MANIFEST_SCHEMA_V1.getValue())
				.addHeader(HttpHeaders.ACCEPT, MediaType.OCI_IMAGE_INDEX.getValue())
				.addHeader(HttpHeaders.ACCEPT_ENCODING, "gzip")
				.addHeader(HttpHeaders.CONNECTION, "close")
				.build();
	}

	private boolean isSuccessCode(int code) {
		return code >= HttpStatus.SC_OK && code < HttpStatus.SC_MULTIPLE_CHOICES;
	}

}
