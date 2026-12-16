package com.jobpilot.verification;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;

/**
 * SSRF guard. A URL is accepted only if it is https on the default port, has no credentials, and every
 * address its host resolves to is a public address (no loopback, private, link-local, CGNAT, multicast, ULA...).
 * Call it again for every redirect hop.
 */
public class UrlSafetyValidator {

    @FunctionalInterface
    public interface Resolver {
        InetAddress[] resolve(String host) throws UnknownHostException;
    }

    private final Resolver resolver;

    public UrlSafetyValidator() {
        this(InetAddress::getAllByName);
    }

    public UrlSafetyValidator(Resolver resolver) {
        this.resolver = resolver;
    }

    public URI validate(String url) throws UnsafeUrlException {
        if (url == null || url.isBlank() || url.length() > 2000) throw new UnsafeUrlException("URL is empty or too long");
        URI uri;
        try {
            uri = URI.create(url.trim());
        } catch (IllegalArgumentException e) {
            throw new UnsafeUrlException("URL is malformed");
        }
        return validate(uri);
    }

    public URI validate(URI uri) throws UnsafeUrlException {
        if (!"https".equalsIgnoreCase(uri.getScheme())) throw new UnsafeUrlException("Only https URLs are allowed");
        if (uri.getRawUserInfo() != null) throw new UnsafeUrlException("URLs with credentials are not allowed");
        if (uri.getPort() != -1 && uri.getPort() != 443) throw new UnsafeUrlException("Only the default https port is allowed");
        String host = uri.getHost();
        if (host == null || host.isBlank()) throw new UnsafeUrlException("URL has no host");
        String h = host.toLowerCase(Locale.ROOT);
        if (h.equals("localhost") || h.endsWith(".localhost") || h.endsWith(".local") || h.endsWith(".internal")
                || h.endsWith(".lan") || h.endsWith(".home.arpa")) {
            throw new UnsafeUrlException("Internal host names are not allowed");
        }
        InetAddress[] addresses;
        try {
            addresses = resolver.resolve(host);
        } catch (UnknownHostException e) {
            throw new UnsafeUrlException("Host could not be resolved");
        }
        if (addresses == null || addresses.length == 0) throw new UnsafeUrlException("Host could not be resolved");
        for (InetAddress a : addresses) {
            if (isBlocked(a)) throw new UnsafeUrlException("Host resolves to a non-public address");
        }
        return uri;
    }

    static boolean isBlocked(InetAddress a) {
        if (a.isAnyLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isSiteLocalAddress()
                || a.isMulticastAddress()) return true;
        byte[] b = a.getAddress();
        if (b.length == 4) {
            int b0 = b[0] & 0xff, b1 = b[1] & 0xff;
            if (b0 == 0) return true;                                   // 0.0.0.0/8
            if (b0 == 100 && b1 >= 64 && b1 <= 127) return true;        // 100.64.0.0/10 CGNAT
            if (b0 == 198 && (b1 == 18 || b1 == 19)) return true;      // 198.18.0.0/15 benchmarking
            if (b0 >= 240) return true;                                 // reserved / broadcast
            if (b0 == 192 && b1 == 0 && (b[2] & 0xff) == 0) return true; // 192.0.0.0/24
        } else if (b.length == 16) {
            if ((b[0] & 0xfe) == 0xfc) return true;                     // fc00::/7 unique local
            // IPv4-mapped / compatible forms that were not normalised to Inet4Address
            boolean mapped = true;
            for (int i = 0; i < 10; i++) if (b[i] != 0) mapped = false;
            if (mapped && (b[10] & 0xff) == 0xff && (b[11] & 0xff) == 0xff) {
                try {
                    return isBlocked(InetAddress.getByAddress(new byte[]{b[12], b[13], b[14], b[15]}));
                } catch (UnknownHostException e) {
                    return true;
                }
            }
        }
        return false;
    }
}
