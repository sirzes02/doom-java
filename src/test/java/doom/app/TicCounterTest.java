package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class TicCounterTest {

    @Test
    void counts35TicsPerSecond() {
        TicCounter tics = new TicCounter();
        assertEquals(0, tics.advanceTo(Duration.ZERO));
        assertEquals(0, tics.advanceTo(Duration.ofMillis(28))); // 0.98 tics
        assertEquals(1, tics.advanceTo(Duration.ofMillis(29))); // 1.015 tics
        assertEquals(1, tics.advanceTo(Duration.ofMillis(58))); // 2.03 tics
        assertEquals(10, tics.advanceTo(Duration.ofMillis(343))); // 12.005 tics
    }

    @Test
    void afterALongPauseItRunsAtMost12Tics() {
        TicCounter tics = new TicCounter();
        assertEquals(TicCounter.MAX_TICS, tics.advanceTo(Duration.ofSeconds(10)));
        assertEquals(1, tics.advanceTo(Duration.ofMillis(10_029)));
    }

    @Test
    void doesNotOverflowAfterManyDays() {
        TicCounter tics = new TicCounter();
        tics.advanceTo(Duration.ofDays(100));
        assertEquals(35, tics.advanceTo(Duration.ofDays(100).plusSeconds(1)) + 23);
    }
}
