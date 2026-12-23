package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static programs.TestUnits.unit;

class GeneratePresetImplTest {

    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    private static List<Unit> gameUnits() {
        return new ArrayList<>(List.of(
                unit("Knight", 30, 5, 50, 0, 0),
                unit("Swordsman", 20, 4, 40, 0, 0),
                unit("Pikeman", 15, 3, 30, 0, 0),
                unit("Archer", 10, 2, 20, 0, 0)));
    }

    private static Map<String, Integer> countByType(Army army) {
        Map<String, Integer> counts = new HashMap<>();
        for (Unit unit : army.getUnits()) {
            counts.merge(unit.getUnitType(), 1, Integer::sum);
        }
        return counts;
    }

    private static int totalCost(Army army) {
        return army.getUnits().stream().mapToInt(Unit::getCost).sum();
    }

    @Test
    void armyFitsIntoPoints() {
        Army army = generator.generate(gameUnits(), 1500);

        assertTrue(totalCost(army) <= 1500);
        assertEquals(totalCost(army), army.getPoints());
    }

    @Test
    void noMoreThanElevenUnitsOfEachType() {
        Army army = generator.generate(gameUnits(), 100_000);

        Map<String, Integer> counts = countByType(army);
        assertEquals(4, counts.size());
        counts.values().forEach(count -> assertEquals(GeneratePresetImpl.MAX_UNITS_PER_TYPE, count));
    }

    @Test
    void gameBudgetIsSpentCompletely() {
        Army army = generator.generate(gameUnits(), 1500);

        Map<String, Integer> counts = countByType(army);
        assertEquals(11, counts.get("Knight"));
        assertEquals(11, counts.get("Swordsman"));
        assertEquals(11, counts.get("Pikeman"));
        assertEquals(9, counts.get("Archer"));
        assertEquals(1500, army.getPoints());
    }

    @Test
    void betterAttackToCostRatioGoesFirst() {
        List<Unit> types = new ArrayList<>(List.of(
                unit("Tank", 50, 5, 50, 0, 0),
                unit("Rogue", 5, 5, 10, 0, 0)));

        Army army = generator.generate(types, 100);

        assertEquals(Map.of("Rogue", 10), countByType(army));
    }

    @Test
    void healthDecidesWhenAttackRatioIsEqual() {
        List<Unit> types = new ArrayList<>(List.of(
                unit("Thin", 10, 2, 20, 0, 0),
                unit("Thick", 20, 2, 20, 0, 0)));

        Army army = generator.generate(types, 40);

        assertEquals(Map.of("Thick", 2), countByType(army));
    }

    @Test
    void namesAreUnique() {
        Army army = generator.generate(gameUnits(), 1500);

        Set<String> names = new HashSet<>();
        army.getUnits().forEach(unit -> names.add(unit.getName()));
        assertEquals(army.getUnits().size(), names.size());
    }

    @Test
    void unitsStandOnDifferentCellsOfComputerSide() {
        Army army = generator.generate(gameUnits(), 1500);

        Set<Integer> cells = new HashSet<>();
        for (Unit unit : army.getUnits()) {
            assertTrue(unit.getxCoordinate() >= 0 && unit.getxCoordinate() < GeneratePresetImpl.COLUMNS);
            assertTrue(unit.getyCoordinate() >= 0 && unit.getyCoordinate() < Battlefield.HEIGHT);
            cells.add(unit.getyCoordinate() * Battlefield.WIDTH + unit.getxCoordinate());
        }
        assertEquals(army.getUnits().size(), cells.size());
    }

    @Test
    void sturdyUnitsStandInFront() {
        Army army = generator.generate(gameUnits(), 1500);

        for (Unit unit : army.getUnits()) {
            if (unit.getUnitType().equals("Knight")) {
                assertEquals(GeneratePresetImpl.FRONT_COLUMN, unit.getxCoordinate());
            }
            if (unit.getUnitType().equals("Archer")) {
                assertTrue(unit.getxCoordinate() < GeneratePresetImpl.FRONT_COLUMN);
            }
        }
    }

    @Test
    void smallArmyStandsInTheMiddle() {
        Army army = generator.generate(gameUnits(), 150);

        assertEquals(3, army.getUnits().size());
        Set<Integer> lines = new HashSet<>();
        army.getUnits().forEach(unit -> lines.add(unit.getyCoordinate()));
        assertEquals(Set.of(9, 10, 11), lines);
    }

    @Test
    void templatesStayUntouched() {
        List<Unit> types = gameUnits();
        Unit knight = types.get(0);

        Army army = generator.generate(types, 1500);

        assertEquals("Knight", knight.getName());
        assertEquals(0, knight.getxCoordinate());
        assertEquals(0, knight.getyCoordinate());
        army.getUnits().forEach(unit -> assertNotSame(knight, unit));
    }

    @Test
    void generatedUnitsAreAlive() {
        Army army = generator.generate(gameUnits(), 1500);

        assertTrue(army.getUnits().stream().allMatch(Unit::isAlive));
    }

    @Test
    void emptyBudgetGivesEmptyArmy() {
        assertTrue(generator.generate(gameUnits(), 0).getUnits().isEmpty());
        assertTrue(generator.generate(gameUnits(), -10).getUnits().isEmpty());
        assertEquals(0, generator.generate(gameUnits(), 10).getPoints());
    }
}
