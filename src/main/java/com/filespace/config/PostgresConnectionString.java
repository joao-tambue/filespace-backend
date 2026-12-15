package com.filespace.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;





public record PostgresConnectionString(String jdbcUrl, String username, String password) {

    public static PostgresConnectionString parse(String connectionString) {
        URI uri = URI.create(connectionString.strip());
        String scheme = uri.getScheme();
        if (!"postgresql".equals(scheme) && !"postgres".equals(scheme)) {
            throw new IllegalArgumentException("Not a PostgreSQL connection string: scheme '" + scheme + "'");
        }

        String[] credentials = uri.getRawUserInfo() == null ? new String[0] : uri.getRawUserInfo().split(":", 2);
        String username = credentials.length > 0 ? decode(credentials[0]) : null;
        String password = credentials.length > 1 ? decode(credentials[1]) : null;

        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
        if (uri.getPort() != -1) {
            jdbcUrl.append(':').append(uri.getPort());
        }
        jdbcUrl.append(uri.getRawPath());
        if (uri.getRawQuery() != null) {

            jdbcUrl.append('?').append(uri.getRawQuery().replace("channel_binding=", "channelBinding="));
        }
        return new PostgresConnectionString(jdbcUrl.toString(), username, password);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
