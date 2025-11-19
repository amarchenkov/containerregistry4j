package io.github.amarchenkov.containerregistry.spec.remote;

/**
 * Pair of access token value and duration to expire in seconds
 */
public record RegistryToken(String token, int expiresInSec) {
}
