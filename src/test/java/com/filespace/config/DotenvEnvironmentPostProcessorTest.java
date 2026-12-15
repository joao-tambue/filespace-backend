package com.filespace.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class DotenvEnvironmentPostProcessorTest {

    @Test
    void parsesQuotedPlainAndExportedValues() {
        var values = DotenvEnvironmentPostProcessor.parse(List.of(
                "# comment",
                "",
                "DATABASE_URL=\"postgresql://u:p@h/db?a=b\"",
                "export REGION=us-east-2",
                "SINGLE='x=y'",
                "not a pair"));

        assertThat(values)
                .containsEntry("DATABASE_URL", "postgresql://u:p@h/db?a=b")
                .containsEntry("REGION", "us-east-2")
                .containsEntry("SINGLE", "x=y")
                .hasSize(3);
    }
}
