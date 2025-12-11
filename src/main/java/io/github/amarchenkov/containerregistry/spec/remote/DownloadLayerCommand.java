package io.github.amarchenkov.containerregistry.spec.remote;

import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.exceptions.BlobFetchException;
import io.github.amarchenkov.containerregistry.name.Reference;
import io.github.amarchenkov.containerregistry.name.Registry;
import io.github.amarchenkov.containerregistry.name.Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;

/**
 * Download single blob infor given folder
 */
@Slf4j
@RequiredArgsConstructor
public final class DownloadLayerCommand {

	private static final String BLOB_URL_PATTERN = "{0}://{1}/v2/{2}/blobs/{3}";

	private final HttpClient client;

	@NotNull
	public Path retrieveLayer(@NotNull Reference reference, @NotNull RegistryToken token, @NotNull Hash layerDigest,
							  @NotNull Path rootPath) throws BlobFetchException {
		Path layerTar = createLayerTar(reference, layerDigest, rootPath);
		downloadBlob(reference, token, layerDigest, layerTar);
		return layerTar;
	}

	private static Path createLayerTar(@NotNull Reference reference, @NotNull Hash layerDigest,
									   @NotNull Path rootPath) throws BlobFetchException {
		try {
			Path layerTarFile = rootPath.resolve(layerDigest + ".tar");
			if (Files.notExists(layerTarFile)) {
				layerTarFile = Files.createFile(rootPath.resolve(layerDigest + ".tar"));
			}
			return layerTarFile;
		} catch (IOException e) {
			throw new BlobFetchException(MessageFormat.format("Unable to create layer tar. {1}/{0}", layerDigest, reference), e);
		}
	}

	private void downloadBlob(@NotNull Reference reference, RegistryToken token, Hash layerDigest,
							  Path targetFile) throws BlobFetchException {
		var request = createRequest(reference, token, layerDigest);

		try (OutputStream output = Files.newOutputStream(targetFile)) {
			downloadBlob(request, output);
		} catch (IOException e) {
			throw new BlobFetchException(MessageFormat.format("Download blob {1}/{0}", layerDigest, reference), e);
		}
	}

	private void downloadBlob(HttpGet request, OutputStream output) throws IOException {
		client.execute(request, response -> {
			if (isResponseSuccess(response)) {
				IOUtils.copyLarge(response.getEntity().getContent(), output);
				return true;
			} else if (isRedirect(response)) {
				if (!response.containsHeader(HttpHeaders.LOCATION)) {
					throw new IllegalStateException("New location has to be set for redirect response");
				}
				downloadBlob(new HttpGet(response.getFirstHeader(HttpHeaders.LOCATION).getValue()), output);
				return true;
			} else {
				throw new ClientProtocolException("Unexpected response status: " + response.getCode());
			}
		});
	}

	private boolean isRedirect(@NotNull ClassicHttpResponse response) {
		return response.getCode() >= HttpStatus.SC_MULTIPLE_CHOICES && response.getCode() < HttpStatus.SC_BAD_REQUEST;
	}

	private static @NotNull HttpGet createRequest(@NotNull Reference reference, @NotNull RegistryToken token, Hash layerDigest) {
		Repository repository = reference.getContext();
		Registry registry = repository.getRegistry();
		String uri = MessageFormat.format(BLOB_URL_PATTERN,
				registry.getSchema(),
				registry.getRegistryName(),
				repository.getShortName(),
				layerDigest
		);

		var request = new HttpGet(uri);
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token.token());
		request.addHeader(HttpHeaders.ACCEPT_ENCODING, "gzip");
		request.addHeader(HttpHeaders.CONNECTION, "close");
		request.addHeader(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.getMimeType());
		request.addHeader(HttpHeaders.ACCEPT, MediaType.DOCKER_MANIFEST_SCHEMA_V2.getValue());
		request.addHeader(HttpHeaders.ACCEPT, MediaType.DOCKER_MANIFEST_LIST.getValue());
		request.addHeader(HttpHeaders.ACCEPT, MediaType.OCI_MANIFEST_SCHEMA_V1.getValue());
		request.addHeader(HttpHeaders.ACCEPT, MediaType.OCI_IMAGE_INDEX.getValue());
		return request;
	}

	private boolean isResponseSuccess(@NotNull ClassicHttpResponse response) {
		return response.getCode() >= HttpStatus.SC_OK && response.getCode() < HttpStatus.SC_REDIRECTION;
	}

}
