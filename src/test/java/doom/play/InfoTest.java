package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Fixed;
import doom.sound.SoundId;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class InfoTest {

    @Test
    void givesTheStepsOfAnAnimation() {
        assertEquals(new State("TROO", 0, false, 10, Action.LOOK, StateId.TROO_STND2), Info.state(StateId.TROO_STND));

        State lamp = Info.state(StateId.COLU);
        assertEquals(0, lamp.frame()); // without the bit of the light
        assertTrue(lamp.bright());
        assertEquals(State.FOREVER, lamp.tics());

        // The last one of the table
        assertEquals(StateId.TECH2LAMP, Info.state(StateId.TECH2LAMP4).next());
    }

    @Test
    void saysWhatAKindOfThingIsLike() {
        ObjectInfo zombie = Info.of(ObjectKind.POSSESSED);
        assertEquals(3004, zombie.mapNumber());
        assertEquals(20, zombie.health());
        assertEquals(SoundId.POSIT1, zombie.seeSound());
        assertEquals(StateId.NULL, zombie.meleeState()); // a 0 in the original
        assertEquals(StateId.POSS_DIE1, zombie.deathState());
        assertEquals(Fixed.fromInt(20), zombie.radius());
        assertEquals(Fixed.fromInt(56), zombie.height());
        assertEquals(Set.of(ObjectFlag.SOLID, ObjectFlag.SHOOTABLE, ObjectFlag.COUNTKILL), zombie.flags());
        assertEquals(StateId.POSS_RAISE1, zombie.raiseState());

        assertEquals(Fixed.fromInt(20), Info.of(ObjectKind.ROCKET).speed());
        assertFalse(Info.of(ObjectKind.PUFF).flags().contains(ObjectFlag.SOLID));
    }

    @Test
    void findsAKindByItsNumberInTheMaps() {
        assertEquals(Optional.of(ObjectKind.TROOP), Info.kindOf(3001));
        assertEquals(Optional.of(ObjectKind.BARREL), Info.kindOf(2035));
        assertEquals(Optional.empty(), Info.kindOf(9999));
        assertEquals(Optional.empty(), Info.kindOf(-1)); // what the kinds that are not in the maps have
    }
}
