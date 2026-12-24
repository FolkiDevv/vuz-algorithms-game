package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static programs.TestUnits.at;
import static programs.TestUnits.deadAt;

class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    private static List<String> cells(List<Edge> path) {
        return path.stream().map(edge -> edge.getX() + ":" + edge.getY()).toList();
    }

    private static void assertConnected(List<Edge> path, Unit from, Unit to) {
        assertEquals(from.getxCoordinate(), path.get(0).getX());
        assertEquals(from.getyCoordinate(), path.get(0).getY());
        assertEquals(to.getxCoordinate(), path.get(path.size() - 1).getX());
        assertEquals(to.getyCoordinate(), path.get(path.size() - 1).getY());
        for (int i = 1; i < path.size(); i++) {
            int dx = Math.abs(path.get(i).getX() - path.get(i - 1).getX());
            int dy = Math.abs(path.get(i).getY() - path.get(i - 1).getY());
            assertTrue(Math.max(dx, dy) == 1, "step " + i + " is not to a neighbour cell");
        }
    }

    @Test
    void shortPathFromTaskExample() {
        Unit attacker = at(1, 2);
        Unit target = at(0, 0);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));

        assertEquals(3, path.size());
        assertConnected(path, attacker, target);
    }

    @Test
    void freeFieldPathHasChebyshevLength() {
        Unit attacker = at(2, 10);
        Unit target = at(24, 4);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));

        assertEquals(23, path.size());
        assertConnected(path, attacker, target);
    }

    @Test
    void longestDiagonalOfField() {
        Unit attacker = at(0, 0);
        Unit target = at(Battlefield.WIDTH - 1, Battlefield.HEIGHT - 1);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of());

        assertEquals(Battlefield.WIDTH, path.size());
        assertConnected(path, attacker, target);
    }

    @Test
    void pathGoesAroundWall() {
        Unit attacker = at(5, 10);
        Unit target = at(15, 10);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        Set<String> wall = new HashSet<>();
        for (int y = 0; y < Battlefield.HEIGHT - 1; y++) {
            units.add(at(10, y));
            wall.add("10:" + y);
        }

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(21, path.size());
        assertConnected(path, attacker, target);
        assertTrue(cells(path).contains("10:20"));
        cells(path).forEach(cell -> assertFalse(wall.contains(cell), "path crosses unit at " + cell));
    }

    @Test
    void surroundedTargetIsUnreachable() {
        Unit attacker = at(2, 2);
        Unit target = at(13, 10);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    units.add(at(13 + dx, 10 + dy));
                }
            }
        }

        assertTrue(finder.getTargetPath(attacker, target, units).isEmpty());
    }

    @Test
    void deadUnitsAreNotObstacles() {
        Unit attacker = at(2, 2);
        Unit target = at(13, 10);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    units.add(deadAt(13 + dx, 10 + dy));
                }
            }
        }

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(12, path.size());
        assertConnected(path, attacker, target);
    }

    @Test
    void targetOutsideFieldGivesEmptyPath() {
        assertTrue(finder.getTargetPath(at(1, 1), at(Battlefield.WIDTH, 5), List.of()).isEmpty());
        assertTrue(finder.getTargetPath(at(1, 1), null, List.of()).isEmpty());
    }
}
