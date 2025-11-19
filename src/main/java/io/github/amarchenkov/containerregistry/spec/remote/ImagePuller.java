package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.core.Platform;
import io.github.amarchenkov.containerregistry.core.manifest.Manifest;
import io.github.amarchenkov.containerregistry.name.Reference;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.HttpClient;
import org.jetbrains.annotations.NotNull;

@Slf4j
public final class ImagePuller {

	private final GetTokenCommand tokenCommand;

	private final GetImageDigestCommand digestCommand;

	private final GetImageManifestCommand manifestCommand;

	public ImagePuller(HttpClient client, ObjectMapper mapper) {
		this.tokenCommand = new GetTokenCommand(client, mapper);
		this.digestCommand = new GetImageDigestCommand(client);
		this.manifestCommand = new GetImageManifestCommand(client, mapper);
	}

	public Image pull(@NotNull Reference reference, @NotNull AuthInfo authInfo, @NotNull Platform platform) {
		RegistryToken token = tokenCommand.retrieveRepositoryToken(reference, authInfo);
		Hash imageDigest = digestCommand.retrieveImageDigest(reference, authInfo, token);
		Manifest manifest = manifestCommand.retrieveManifest(reference, token, imageDigest, platform);
		return null;
	}

}
