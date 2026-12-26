package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitable = new ArrayList<>();
        if (unitsByRow == null) {
            return suitable;
        }
        Unit[] frontByLine = new Unit[Battlefield.HEIGHT];
        for (List<Unit> row : unitsByRow) {
            if (row == null) {
                continue;
            }
            for (Unit unit : row) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int y = unit.getyCoordinate();
                if (y < 0 || y >= Battlefield.HEIGHT) {
                    continue;
                }
                if (frontByLine[y] == null || isCloserToEnemy(unit, frontByLine[y], isLeftArmyTarget)) {
                    frontByLine[y] = unit;
                }
            }
        }
        for (Unit unit : frontByLine) {
            if (unit != null) {
                suitable.add(unit);
            }
        }
        return suitable;
    }

    private boolean isCloserToEnemy(Unit candidate, Unit current, boolean isLeftArmyTarget) {
        if (isLeftArmyTarget) {
            return candidate.getxCoordinate() > current.getxCoordinate();
        }
        return candidate.getxCoordinate() < current.getxCoordinate();
    }
}
