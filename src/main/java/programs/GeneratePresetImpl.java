package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    static final int MAX_UNITS_PER_TYPE = 11;
    static final int FRONT_COLUMN = 2;
    static final int COLUMNS = 3;

    private static final int CAPACITY = COLUMNS * Battlefield.HEIGHT;
    private static final int[] LINES_FROM_CENTER = linesFromCenter();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>();
        if (unitList != null) {
            for (Unit type : unitList) {
                if (type != null && type.getCost() > 0) {
                    types.add(type);
                }
            }
        }
        types.sort(GeneratePresetImpl::compareEfficiency);

        List<List<Unit>> squads = new ArrayList<>();
        int budget = Math.max(maxPoints, 0);
        int spent = 0;
        int total = 0;
        for (Unit type : types) {
            int count = Math.min(MAX_UNITS_PER_TYPE, (budget - spent) / type.getCost());
            count = Math.min(count, CAPACITY - total);
            if (count <= 0) {
                continue;
            }
            List<Unit> squad = new ArrayList<>(count);
            for (int number = 1; number <= count; number++) {
                squad.add(copyOf(type, number));
            }
            squads.add(squad);
            spent += count * type.getCost();
            total += count;
        }

        Army army = new Army(arrange(squads, total));
        army.setPoints(spent);
        return army;
    }

    private static int compareEfficiency(Unit first, Unit second) {
        int byAttack = Long.compare((long) second.getBaseAttack() * first.getCost(),
                (long) first.getBaseAttack() * second.getCost());
        if (byAttack != 0) {
            return byAttack;
        }
        return Long.compare((long) second.getHealth() * first.getCost(),
                (long) first.getHealth() * second.getCost());
    }

    private static Unit copyOf(Unit type, int number) {
        Unit unit = new Unit(type.getUnitType() + " " + number, type.getUnitType(), type.getHealth(),
                type.getBaseAttack(), type.getCost(), type.getAttackType(),
                type.getAttackBonuses(), type.getDefenceBonuses(), 0, 0);
        unit.setAlive(true);
        return unit;
    }

    private static List<Unit> arrange(List<List<Unit>> squads, int total) {
        squads.sort(Comparator.comparingInt((List<Unit> squad) -> squad.get(0).getHealth()).reversed());
        List<Unit> units = new ArrayList<>(total);
        for (List<Unit> squad : squads) {
            for (Unit unit : squad) {
                int place = units.size();
                unit.setxCoordinate(FRONT_COLUMN - place / Battlefield.HEIGHT);
                unit.setyCoordinate(LINES_FROM_CENTER[place % Battlefield.HEIGHT]);
                units.add(unit);
            }
        }
        return units;
    }

    private static int[] linesFromCenter() {
        int[] lines = new int[Battlefield.HEIGHT];
        int center = Battlefield.HEIGHT / 2;
        for (int i = 0; i < lines.length; i++) {
            int shift = (i + 1) / 2;
            lines[i] = i % 2 == 0 ? center + shift : center - shift;
        }
        return lines;
    }
}
