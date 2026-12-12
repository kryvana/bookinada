package com.bookinada.hotel_service.domain_test;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Readable, deterministic UUIDs for tests: id("R234") always gives the same UUID. */
public final class TestIds {

    private TestIds() {}

    public static UUID id(String label) {
        return UUID.nameUUIDFromBytes(label.getBytes(StandardCharsets.UTF_8));
    }
}
