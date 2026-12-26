package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static programs.TestUnits.at;
import static programs.TestUnits.deadAt;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @Test
    void computerAttacksNearestPlayerUnitInLine() {
        Unit front = at(24, 5);
        Unit hidden = at(26, 5);
        Unit lonely = at(25, 7);

        List<Unit> suitable = finder.getSuitableUnits(
                List.of(List.of(front), List.of(lonely), List.of(hidden)), false);

        assertEquals(2, suitable.size());
        assertTrue(suitable.contains(front));
        assertTrue(suitable.contains(lonely));
    }

    @Test
    void playerAttacksRightmostComputerUnitInLine() {
        Unit hidden = at(0, 3);
        Unit middle = at(1, 3);
        Unit front = at(2, 3);
        Unit lonely = at(0, 10);

        List<Unit> suitable = finder.getSuitableUnits(
                List.of(List.of(hidden, lonely), List.of(middle), List.of(front)), true);

        assertEquals(2, suitable.size());
        assertTrue(suitable.contains(front));
        assertTrue(suitable.contains(lonely));
    }

    @Test
    void fullFormationGivesOnlyFrontColumn() {
        List<List<Unit>> rows = new ArrayList<>();
        for (int x = 24; x <= 26; x++) {
            List<Unit> row = new ArrayList<>();
            for (int y = 0; y < Battlefield.HEIGHT; y++) {
                row.add(at(x, y));
            }
            rows.add(row);
        }

        List<Unit> suitable = finder.getSuitableUnits(rows, false);

        assertEquals(Battlefield.HEIGHT, suitable.size());
        assertTrue(suitable.stream().allMatch(unit -> unit.getxCoordinate() == 24));
    }

    @Test
    void deadUnitDoesNotCoverUnitBehind() {
        Unit behind = at(25, 4);

        List<Unit> suitable = finder.getSuitableUnits(
                List.of(List.of(deadAt(24, 4)), List.of(behind), List.of()), false);

        assertEquals(List.of(behind), suitable);
    }

    @Test
    void deadUnitIsNotSuitable() {
        List<Unit> suitable = finder.getSuitableUnits(
                List.of(List.of(deadAt(0, 1)), List.of(), List.of(deadAt(2, 8))), true);

        assertTrue(suitable.isEmpty());
    }

    @Test
    void emptyArmyGivesEmptyList() {
        assertTrue(finder.getSuitableUnits(List.of(List.of(), List.of(), List.of()), false).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
        assertTrue(finder.getSuitableUnits(null, true).isEmpty());
    }

    @Test
    void resultCanBeShuffled() {
        List<Unit> suitable = finder.getSuitableUnits(
                List.of(List.of(at(24, 1), at(24, 2)), List.of(at(25, 3))), false);

        assertDoesNotThrow(() -> Collections.shuffle(suitable));
        assertEquals(3, suitable.size());
    }
}
