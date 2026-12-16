package com.jobpilot.verification;

import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static org.junit.jupiter.api.Assertions.*;

class UrlSafetyValidatorTest {

    private static UrlSafetyValidator resolvingTo(String ip) {
        return new UrlSafetyValidator(host -> new InetAddress[]{InetAddress.getByName(ip)});
    }

    @Test
    void acceptsHttpsUrlOnPublicAddress() throws Exception {
        assertNotNull(resolvingTo("93.184.216.34").validate("https://boards.greenhouse.io/acme/jobs/1"));
    }

    @Test
    void rejectsHttp() {
        assertThrows(UnsafeUrlException.class, () -> resolvingTo("93.184.216.34").validate("http://example.com/a"));
    }

    @Test
    void rejectsOtherSchemes() {
        UrlSafetyValidator v = resolvingTo("93.184.216.34");
        assertThrows(UnsafeUrlException.class, () -> v.validate("file:///etc/passwd"));
        assertThrows(UnsafeUrlException.class, () -> v.validate("ftp://example.com/x"));
        assertThrows(UnsafeUrlException.class, () -> v.validate("gopher://example.com"));
    }

    @Test
    void rejectsPrivateAndInternalAddresses() {
        for (String ip : new String[]{"127.0.0.1", "10.1.2.3", "172.16.5.5", "192.168.1.10", "169.254.169.254",
                "0.0.0.0", "100.64.0.1", "::1", "fd00::1", "fe80::1", "::ffff:10.0.0.1"}) {
            assertThrows(UnsafeUrlException.class, () -> resolvingTo(ip).validate("https://example.com/x"), ip);
        }
    }

    @Test
    void rejectsIfAnyResolvedAddressIsPrivate() {
        UrlSafetyValidator v = new UrlSafetyValidator(h -> new InetAddress[]{
                InetAddress.getByName("93.184.216.34"), InetAddress.getByName("10.0.0.5")});
        assertThrows(UnsafeUrlException.class, () -> v.validate("https://example.com/x"));
    }

    @Test
    void rejectsCredentialsPortsAndLocalHostNames() {
        UrlSafetyValidator v = resolvingTo("93.184.216.34");
        assertThrows(UnsafeUrlException.class, () -> v.validate("https://user:pw@example.com/x"));
        assertThrows(UnsafeUrlException.class, () -> v.validate("https://example.com:8443/x"));
        assertThrows(UnsafeUrlException.class, () -> v.validate("https://localhost/x"));
        assertThrows(UnsafeUrlException.class, () -> v.validate("https://db.internal/x"));
    }

    @Test
    void rejectsUnresolvableHostAndGarbage() {
        UrlSafetyValidator v = new UrlSafetyValidator(h -> { throw new java.net.UnknownHostException(h); });
        assertThrows(UnsafeUrlException.class, () -> v.validate("https://nope.example/x"));
        assertThrows(UnsafeUrlException.class, () -> v.validate("not a url"));
        assertThrows(UnsafeUrlException.class, () -> v.validate(""));
    }
}
