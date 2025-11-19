package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.auth.AuthStrategy;
import io.github.amarchenkov.containerregistry.exceptions.NotRegistryException;
import io.github.amarchenkov.containerregistry.name.Reference;
import io.github.amarchenkov.containerregistry.name.Registry;
import io.github.amarchenkov.containerregistry.name.Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.auth.AuthenticationException;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.text.MessageFormat;

/**
 * Command to exchange AuthInfo to scoped token
 */
@Slf4j
@RequiredArgsConstructor
public final class GetTokenCommand {

	private static final String REPOSITORY_URL_TEMPLATE = "{0}://{1}/v2/";

	private final HttpClient httpClient;

	private final ObjectMapper mapper;

	public @NotNull RegistryToken retrieveRepositoryToken(@NotNull Reference reference, @NotNull AuthInfo authInfo) {
		Repository repository = reference.getContext();
		RealmAndService realmAndService = getRealmAndService(repository.getRegistry());

		ClassicHttpRequest request = ClassicRequestBuilder.get(realmAndService.realm())
				.addParameter("service", realmAndService.service())
				.addParameter("account", StringUtils.defaultIfBlank(authInfo.getUsername(), ""))
				.addParameter("scope", repository.getScope("pull"))
				.build();
		AuthStrategy.of(authInfo).apply(request);

		try {
			return httpClient.execute(request, response -> {
				JsonNode body = mapper.readTree(response.getEntity().getContent());
				if (body.has("token")) {
					return new RegistryToken(body.get("token").asText(), body.get("expires_in").asInt(0));
				}
				throw new AuthenticationException("[token] field is not present in response for host " + reference);
			});
		} catch (IOException e) {
			throw new NotRegistryException(MessageFormat.format("Got an error while getting access token for registry {0}", reference), e);
		}
	}

	private @NotNull RealmAndService getRealmAndService(@NotNull Registry registry) {
		final String uri = MessageFormat.format(REPOSITORY_URL_TEMPLATE, registry.getSchema(), registry.getRegistryName());

		try {
			Header wwwAuthenticateHeader = httpClient.execute(ClassicRequestBuilder.get(uri).build(), response -> {
				if (response.getCode() == HttpStatus.SC_UNAUTHORIZED) {
					return response.getFirstHeader(HttpHeaders.WWW_AUTHENTICATE);
				}
				throw new AuthenticationException(MessageFormat.format("Response from registry {0} /v2 endpoint must be 401", registry));
			});
			return parseWwwAuthenticate(wwwAuthenticateHeader);
		} catch (IOException e) {
			throw new NotRegistryException(MessageFormat.format("Resource of host {0} is not a container registry", registry), e);
		}
	}

	private @NotNull RealmAndService parseWwwAuthenticate(@NotNull Header header) {
		String value = header.getValue();
		value = value.replace("Bearer ", "");
		String[] params = value.split(",");
		String realm = null;
		String service = null;
		for (String param : params) {
			String[] keyValue = param.split("=");
			if ("realm".equals(keyValue[0])) {
				realm = keyValue[1].replace("\"", "");
			}
			if ("service".equals(keyValue[0])) {
				service = keyValue[1].replace("\"", "");
			}
		}
		return new RealmAndService(realm, service);
	}

	private record RealmAndService(String realm, String service) {
	}

}
