package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int CELLS = Battlefield.WIDTH * Battlefield.HEIGHT;
    private static final int UNVISITED = -1;
    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null
                || !Battlefield.contains(attackUnit.getxCoordinate(), attackUnit.getyCoordinate())
                || !Battlefield.contains(targetUnit.getxCoordinate(), targetUnit.getyCoordinate())) {
            return new ArrayList<>();
        }
        int start = cell(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        int target = cell(targetUnit.getxCoordinate(), targetUnit.getyCoordinate());
        boolean[] blocked = obstacles(attackUnit, targetUnit, existingUnitList);
        int[] previous = search(start, target, blocked);
        if (previous[target] == UNVISITED) {
            return new ArrayList<>();
        }
        return restorePath(previous, start, target);
    }

    private boolean[] obstacles(Unit attackUnit, Unit targetUnit, List<Unit> units) {
        boolean[] blocked = new boolean[CELLS];
        if (units == null) {
            return blocked;
        }
        for (Unit unit : units) {
            if (unit == null || unit == attackUnit || unit == targetUnit || !unit.isAlive()) {
                continue;
            }
            if (Battlefield.contains(unit.getxCoordinate(), unit.getyCoordinate())) {
                blocked[cell(unit.getxCoordinate(), unit.getyCoordinate())] = true;
            }
        }
        return blocked;
    }

    private int[] search(int start, int target, boolean[] blocked) {
        int[] previous = new int[CELLS];
        Arrays.fill(previous, UNVISITED);
        int[] queue = new int[CELLS];
        int head = 0;
        int tail = 0;
        previous[start] = start;
        queue[tail++] = start;
        while (head < tail && previous[target] == UNVISITED) {
            int current = queue[head++];
            int x = current % Battlefield.WIDTH;
            int y = current / Battlefield.WIDTH;
            for (int[] direction : DIRECTIONS) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];
                if (!Battlefield.contains(nextX, nextY)) {
                    continue;
                }
                int next = cell(nextX, nextY);
                if (blocked[next] || previous[next] != UNVISITED) {
                    continue;
                }
                previous[next] = current;
                queue[tail++] = next;
            }
        }
        return previous;
    }

    private List<Edge> restorePath(int[] previous, int start, int target) {
        List<Edge> path = new ArrayList<>();
        int current = target;
        while (current != start) {
            path.add(new Edge(current % Battlefield.WIDTH, current / Battlefield.WIDTH));
            current = previous[current];
        }
        path.add(new Edge(start % Battlefield.WIDTH, start / Battlefield.WIDTH));
        Collections.reverse(path);
        return path;
    }

    private static int cell(int x, int y) {
        return y * Battlefield.WIDTH + x;
    }
}
