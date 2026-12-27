package io.github.amarchenkov.containerregistry.spec.tarball;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.core.MediaType;
import io.github.amarchenkov.containerregistry.name.Options;
import io.github.amarchenkov.containerregistry.name.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 *
 */
class DockerImageReaderTest {

	private static final DockerImageReader READER = new DockerImageReader(new ObjectMapper());

	@Test
	@DisplayName("Read from docker save")
	void shouldReadDockerImageFromTarball() throws URISyntaxException {
		Image image = READER.readImageFromPath(Path.of(getClass().getClassLoader().getResource("images/alpine.tar").toURI()), Tag.of("alpine:latest", Options.DEFAULT));

		assertNotNull(image);
		assertNotNull(image.getImageId());
		assertNotNull(image.getDigest());
		assertEquals("9234e8fb04c47cfe0f49931e4ac7eb76fa904e33b7f8576aec0501c085f02516", image.getImageId().getHex());
		assertEquals("sha256", image.getDigest().getAlgorithm());
		assertEquals("f52b8be72f2aa51c640b218a549e210d2eeb52039aa0f8e50cefd502c17b9a49", image.getDigest().getHex());
		assertEquals("sha256", image.getDigest().getAlgorithm());
		assertEquals(345, image.getSize());
		assertEquals(MediaType.DOCKER_MANIFEST_SCHEMA_V2, image.getMediaType());

		assertNotNull(image.getManifest());
		assertEquals(MediaType.DOCKER_MANIFEST_SCHEMA_V2, image.getManifest().getMediaType());
		assertEquals(2, image.getManifest().getSchemaVersion());

		assertNotNull(image.getConfigFile());
		assertEquals("amd64", image.getConfigFile().getArchitecture());
		assertEquals("linux", image.getConfigFile().getOs());
		assertEquals(1, image.getConfigFile().getHistoryOfNotEmptyLayers().length);
		assertEquals("ADD alpine-minirootfs-3.22.1-x86_64.tar.gz / # buildkit", image.getConfigFile().getHistoryOfNotEmptyLayers()[0].getCreatedBy());

		assertNotNull(image.getLayers());
		assertEquals(1, image.getLayers().length);
		assertEquals("ADD alpine-minirootfs-3.22.1-x86_64.tar.gz / # buildkit", image.getLayers()[0].getCommand());
	}

}