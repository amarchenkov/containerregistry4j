package io.github.amarchenkov.containerregistry.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthInfoTest {

	@Test
	@DisplayName("No auth")
	void shouldHasOnlyRegistryAddress() {
		AuthInfo basicAuthInfo = AuthInfo.anonymouse();

		assertEquals(AuthInfo.DEFAULT_REGISTRY_ADDRESS, basicAuthInfo.getRegistryAddress());
		assertNull(basicAuthInfo.getUsername());
		assertNull(basicAuthInfo.getRegistryToken());
		assertNull(basicAuthInfo.getPassword());
		assertNull(basicAuthInfo.getAuth());
		assertNull(basicAuthInfo.getIdentityToken());
	}

	@Test
	@DisplayName("Basic auth")
	void shouldHaveUsernameAndPassword() {
		AuthInfo basicAuthInfo = AuthInfo.basic("user", "password");

		assertEquals("user", basicAuthInfo.getUsername());
		assertEquals("password", basicAuthInfo.getPassword());
		assertEquals(AuthInfo.DEFAULT_REGISTRY_ADDRESS, basicAuthInfo.getRegistryAddress());
		assertNull(basicAuthInfo.getRegistryToken());
		assertNull(basicAuthInfo.getAuth());
		assertNull(basicAuthInfo.getIdentityToken());
	}

	@Test
	@DisplayName("Bearer auth")
	void shouldHasToken() {
		AuthInfo basicAuthInfo = AuthInfo.bearer("token");

		assertEquals("token", basicAuthInfo.getRegistryToken());
		assertEquals(AuthInfo.DEFAULT_REGISTRY_ADDRESS, basicAuthInfo.getRegistryAddress());
		assertNull(basicAuthInfo.getUsername());
		assertNull(basicAuthInfo.getPassword());
		assertNull(basicAuthInfo.getAuth());
		assertNull(basicAuthInfo.getIdentityToken());
	}

}