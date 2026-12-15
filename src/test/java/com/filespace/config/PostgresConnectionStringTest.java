package com.filespace.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class PostgresConnectionStringTest {

    @Test
    void convertsNeonUrlToJdbc() {
        var parsed = PostgresConnectionString.parse(
                "postgresql://neondb_owner:p%40ss@ep-cool-1-pooler.us-east-2.aws.neon.tech/neondb"
                        + "?sslmode=require&channel_binding=require");

        assertThat(parsed.jdbcUrl()).isEqualTo(
                "jdbc:postgresql://ep-cool-1-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require&channelBinding=require");
        assertThat(parsed.username()).isEqualTo("neondb_owner");
        assertThat(parsed.password()).isEqualTo("p@ss");
    }

    @Test
    void keepsExplicitPort() {
        var parsed = PostgresConnectionString.parse("postgres://u:p@localhost:5433/app");

        assertThat(parsed.jdbcUrl()).isEqualTo("jdbc:postgresql://localhost:5433/app");
    }

    @Test
    void rejectsOtherSchemes() {
        assertThatIllegalArgumentException().isThrownBy(() -> PostgresConnectionString.parse("mysql://u:p@h/db"));
    }
}
