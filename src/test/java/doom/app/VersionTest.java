package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class VersionTest {

    @Test
    void versionTextSplitsTheVersionLikeTheOriginalBanner() {
        assertEquals("1.10", Version.versionText());
    }
}
