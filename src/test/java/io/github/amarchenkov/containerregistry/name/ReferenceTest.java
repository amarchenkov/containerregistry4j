package io.github.amarchenkov.containerregistry.name;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReferenceTest {

	@Test
	@DisplayName("Parse image tag")
	void shouldParseTagReference() {
		final Reference ref = Reference.parse("nginx:latest", new Options());

		assertEquals("index.docker.io/library/nginx:latest", ref.getName());
		assertEquals("latest", ref.getIdentifier());
	}

	@Test
	@DisplayName("Parse image digest")
	void shouldParseDigestReference() {
		final Reference ref = Reference.parse("nginx@sha256:3d8957cb61d0223de2ab1aa2ec91d29796eb82a81cdcc1e968c090c29606d648", new Options());

		assertEquals("index.docker.io/library/nginx@sha256:3d8957cb61d0223de2ab1aa2ec91d29796eb82a81cdcc1e968c090c29606d648", ref.getName());
		assertEquals("sha256:3d8957cb61d0223de2ab1aa2ec91d29796eb82a81cdcc1e968c090c29606d648", ref.getIdentifier());
	}

}