// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AtomicFileWriterTest {
    @Test
    void writesAndReplacesTargetWithoutLeavingTempFile(@TempDir Path tempDir) throws IOException {
        Path target = tempDir.resolve("players.yml");
        Path temp = tempDir.resolve("players.yml.tmp");

        AtomicFileWriter.writeUtf8(target, temp, "first: true\n");
        assertEquals("first: true\n", Files.readString(target));
        assertFalse(Files.exists(temp));

        AtomicFileWriter.writeUtf8(target, temp, "second: true\n");
        assertEquals("second: true\n", Files.readString(target));
        assertFalse(Files.exists(temp));
    }
}
