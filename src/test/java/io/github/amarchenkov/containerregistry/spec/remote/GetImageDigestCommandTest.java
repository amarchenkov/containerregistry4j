package io.github.amarchenkov.containerregistry.spec.remote;

import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.name.Options;
import io.github.amarchenkov.containerregistry.name.Reference;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.junit.jupiter.api.Test;

/**
 *
 */
class GetImageDigestCommandTest {

	@Test
	void test() {
		CloseableHttpClient client = HttpClients.createDefault();
		GetImageDigestCommand command = new GetImageDigestCommand(client);
		Hash digest = command.retrieveImageDigest(Reference.parse("nginx:latest", Options.DEFAULT), AuthInfo.anonymouse(), new RegistryToken("", 0));
//		Hash digest = command.retrieveImageDigest(Reference.parse("amarchenkov/multy-category-image", Options.DEFAULT), AuthInfo.basic("amarchenkov", "!zsifhgv^FGysehgf7v6"));
		System.out.println("Buy");
	}

}