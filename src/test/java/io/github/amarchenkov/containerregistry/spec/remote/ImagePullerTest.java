package io.github.amarchenkov.containerregistry.spec.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.auth.AuthInfo;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.name.Options;
import io.github.amarchenkov.containerregistry.name.Reference;
import org.apache.hc.client5.http.impl.DefaultRedirectStrategy;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 *
 */
class ImagePullerTest {

	@Test
	@Disabled
	void shouldPullImage() {
		CloseableHttpClient aDefault = HttpClients.custom().setRedirectStrategy(new DefaultRedirectStrategy()).build();
		var puller = new ImagePuller(aDefault, new ObjectMapper());

		Image image = puller.pull(Reference.parse("nginx:latest", Options.DEFAULT), AuthInfo.anonymouse());

		System.out.println("Bye");

	}

}