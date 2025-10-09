package io.github.amarchenkov.containerregistry.spec.remote;

import io.github.amarchenkov.containerregistry.auth.Credentials;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.name.Reference;
import lombok.RequiredArgsConstructor;
import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpHead;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 *
 */
@RequiredArgsConstructor
public final class GetImageDigestCommand {

	private static final String DIGEST_HEADER = "Docker-Content-Digest";

	private final HttpClient httpClient;

	@NotNull
	public Hash retrieveImageDigest(@NotNull Reference reference, Credentials credentials) {
		final var head = new HttpHead(reference.getContext().toString());

		try {
			return httpClient.execute(head, response -> {
				if (response.containsHeader(DIGEST_HEADER)) {
					String headerValue = response.getLastHeader(DIGEST_HEADER).getValue();
					return Hash.parse(headerValue);
				}
				throw new ClientProtocolException("Missing [" + DIGEST_HEADER + "] header");
			});
		} catch (IOException e) {
			throw new RuntimeException("Failed to retrieve [" + DIGEST_HEADER + "] header", e);
		}
	}

}
