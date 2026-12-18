package dev.echoesofeverspring.gui.api;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GuiThemeTest {
    @Test
    void stableIdsNameTheAssetFolders() {
        assertEquals("spring", GuiTheme.SPRING.id());
        assertEquals("abyss", GuiTheme.ABYSS.id());
        assertEquals(GuiTheme.SPRING, GuiTheme.DEFAULT);
    }

    @Test
    void byIdRoundTripsAndIgnoresCase() {
        for (GuiTheme theme : GuiTheme.values()) {
            assertEquals(Optional.of(theme), GuiTheme.byId(theme.id()));
            assertEquals(Optional.of(theme), GuiTheme.byId(theme.id().toUpperCase()));
        }
    }

    @Test
    void unknownOrNullIdIsEmptyNotDefault() {
        assertEquals(Optional.empty(), GuiTheme.byId("corrupt"));
        assertEquals(Optional.empty(), GuiTheme.byId(""));
        assertEquals(Optional.empty(), GuiTheme.byId(null));
    }

    @Test
    void idsAreUnique() {
        assertEquals(GuiTheme.values().length, Arrays.stream(GuiTheme.values()).map(GuiTheme::id).distinct().count());
    }
}
