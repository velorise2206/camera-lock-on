package com.velorise.cameralockon;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntitySelectorStateTest {

    @Test
    void savesAndIsolatesStatePerScreenKey() {
        EntitySelectorState.save("blacklist-test", "zombie", 12, "minecraft:zombie");
        EntitySelectorState.save("aimpoint-test", "skeleton", 4, "minecraft:skeleton");

        EntitySelectorState.State s1 = EntitySelectorState.get("blacklist-test");
        EntitySelectorState.State s2 = EntitySelectorState.get("aimpoint-test");

        assertEquals("zombie", s1.searchText());
        assertEquals(12, s1.scrollOffset());
        assertEquals("minecraft:zombie", s1.highlightedEntityId());

        assertEquals("skeleton", s2.searchText());
        assertEquals(4, s2.scrollOffset());
        assertEquals("minecraft:skeleton", s2.highlightedEntityId());
    }

    @Test
    void clampsNegativeScrollAndHandlesNulls() {
        EntitySelectorState.save("null-safety-test", null, -5, null);
        EntitySelectorState.State s = EntitySelectorState.get("null-safety-test");
        assertNotNull(s.searchText());
        assertTrue(s.scrollOffset() >= 0, "Scroll offset must not be negative");
        assertNotNull(s.highlightedEntityId());
    }
}
