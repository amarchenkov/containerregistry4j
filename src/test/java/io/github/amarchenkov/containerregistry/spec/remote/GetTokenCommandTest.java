package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.name.Options;
import io.github.amarchenkov.containerregistry.name.Reference;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 *
 */
class GetTokenCommandTest {

	@Test
	void shouldObtainToken() {
		CloseableHttpClient client = HttpClients.createDefault();
		var mapper = new ObjectMapper();

		var command = new GetTokenCommand(client, mapper);
		RegistryToken token = command.retrieveRepositoryToken(Reference.parse("nginx:latest", Options.DEFAULT), AuthInfo.anonymouse());

		System.out.println("Buy");

	}

}