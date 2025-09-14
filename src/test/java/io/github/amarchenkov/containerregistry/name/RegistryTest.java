package io.github.amarchenkov.containerregistry.name;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {

	@ParameterizedTest
	@DisplayName("Check scheme for domain names")
	@CsvSource({
			"index.docker.io,https",
			"10.2.3.4:5000,http",
			"::1,http",
			"ghcr.io,https",
			"localhost:5000,http",
			"127.0.0.1,http",
			"127.0.0.1:5000,http",
			"10.2.3.4:5000,http",
			"test.local:1234,http",
	})
	void shouldReturnCorrectScheme(String domain, String scheme) {
		Registry registry = Registry.of(domain, new Options().weakValidation());

		assertNotNull(registry);
		assertEquals(scheme, registry.getSchema());
	}

}