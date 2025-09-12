package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.apache.commons.net.util.SubnetUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.text.MessageFormat;
import java.util.Set;

/**
 * Docker registry name in a structured form
 */
@Slf4j
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Registry {

	private static final String LOCALHOST_REG_EX = ".*\\.local(?:host)?(?::\\d{1,5})?$";

	private static final String LOOPBACK_REG_EX = "127\\.0\\.0\\.1";

	private static final String LOOPBACK_IP_V6_REGEX = "::1";

	private static final SubnetUtils[] CIDR = {
			new SubnetUtils("10.0.0.0/8"),
			new SubnetUtils("172.16.0.0/12"),
			new SubnetUtils("192.168.0.0/16")
	};

	@Getter
	private final String registryName;

	private final boolean insecure;

	public Repository asRepository(Set<String> repo) {
		//		return Repository.of(this, StringUtils.join(repo, "/"));
		return null;
	}

	public String getSchema() {
		if (this.insecure || isRFC1918() || Strings.CS.startsWith(registryName, "localhost:") || registryName.matches(LOCALHOST_REG_EX)
			|| registryName.matches(LOOPBACK_REG_EX) || registryName.matches(LOOPBACK_IP_V6_REGEX)) {
			return "http";
		}
		return "https";
	}

	private boolean isRFC1918() {
		String ipStr = StringUtils.split(registryName, ":")[0];

		try {
			InetAddress ip = InetAddress.getByName(ipStr);
			log.debug("IP address: {}", ip);
		} catch (UnknownHostException e) {
			log.info("Invalid IP address - {}", ipStr);
			return false;
		}

		for (SubnetUtils cidr : CIDR) {
			if (cidr.getInfo().isInRange(ipStr)) {
				return true;
			}
		}
		return false;
	}

	public String getScope() {
		return "registry:catalog:*";
	}

	@Override
	public String toString() {
		return registryName;
	}

	@Contract("_, _ -> new")
	public static @NotNull Registry of(String name, @NotNull Options options) {
		if (options.isStrict() && StringUtils.isBlank(name)) {
			throw new BadNameException("Strict validation requires the registry to be explicitly defined");
		}

		checkRegistryName(name);

		if (StringUtils.isBlank(name)) {
			name = Options.DEFAULT_REGISTRY;
		}

		if (Options.DEFAULT_REGISTRY_ALIAS.equals(name)) {
			name = Options.DEFAULT_REGISTRY;
		}

		return new Registry(name, options.isInsecure());
	}

	private static void checkRegistryName(String registryName) {
		try {
			final URI uri = URI.create("//" + registryName);
			if (!Strings.CS.contains(uri.getAuthority(), registryName)) {
				throw new BadNameException(MessageFormat.format("Must be valid RFC 3986 URI. Got {0}", uri));
			}
		} catch (IllegalArgumentException e) {
			throw new BadNameException("Must be valid RFC 3986 URI", e);
		}
	}

}
