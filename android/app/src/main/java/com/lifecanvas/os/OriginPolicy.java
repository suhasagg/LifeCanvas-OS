package com.lifecanvas.os;

import java.net.URI;
import java.util.Locale;

/** An explicitly selected origin is the only origin allowed in the embedded browser. */
final class OriginPolicy {
    private OriginPolicy() {}
    static URI parse(String value) {
        try {
            URI u = new URI(value.trim());
            if (u.getHost() == null || u.getRawUserInfo() != null || u.getPort() > 65535 || u.getPort() == 0)
                return null;
            if (!"https".equalsIgnoreCase(u.getScheme()) && !"http".equalsIgnoreCase(u.getScheme()))
                return null;
            return u;
        } catch (Exception e) { return null; }
    }
    static String server(String value, boolean debug) {
        URI u = parse(value);
        if (u == null || u.getRawQuery() != null || u.getRawFragment() != null ||
            !(u.getRawPath().isEmpty() || "/".equals(u.getRawPath()))) return null;
        String host = u.getHost().toLowerCase(Locale.ROOT);
        String scheme = u.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("https") && !(debug && (host.equals("10.0.2.2") ||
                host.equals("localhost") || host.equals("127.0.0.1")))) return null;
        return scheme + "://" + host + (u.getPort() == -1 ? "" : ":" + u.getPort()) + "/";
    }
    private static int port(URI u) {
        return u.getPort() != -1 ? u.getPort() : ("https".equalsIgnoreCase(u.getScheme()) ? 443 : 80);
    }
    static boolean same(String a, String b) {
        URI x = parse(a), y = parse(b);
        return x != null && y != null && x.getScheme().equalsIgnoreCase(y.getScheme()) &&
            x.getHost().equalsIgnoreCase(y.getHost()) && port(x) == port(y);
    }
    static boolean externalHttps(String value) {
        URI u = parse(value);
        return u != null && "https".equalsIgnoreCase(u.getScheme());
    }
}
