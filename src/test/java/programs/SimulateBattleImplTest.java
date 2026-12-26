package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static programs.TestUnits.fighter;

class SimulateBattleImplTest {

    private final List<String> journal = new ArrayList<>();
    private final List<Unit[]> log = new ArrayList<>();
    private final PrintBattleLog printer = (attacker, target) -> log.add(new Unit[]{attacker, target});

    private void battle(List<Unit> playerUnits, boolean playerPassive,
                        List<Unit> computerUnits, boolean computerPassive) throws InterruptedException {
        battle(new SimulateBattleImpl(printer), playerUnits, playerPassive, computerUnits, computerPassive);
    }

    private void battle(SimulateBattleImpl simulator, List<Unit> playerUnits, boolean playerPassive,
                        List<Unit> computerUnits, boolean computerPassive) throws InterruptedException {
        Army player = new Army(playerUnits);
        Army computer = new Army(computerUnits);
        for (Unit unit : playerUnits) {
            unit.setProgram(new ScriptedProgram(unit, player, computer, journal, playerPassive));
        }
        for (Unit unit : computerUnits) {
            unit.setProgram(new ScriptedProgram(unit, computer, player, journal, computerPassive));
        }
        simulator.simulate(player, computer);
    }

    private static List<Unit> units(Unit... units) {
        return new ArrayList<>(List.of(units));
    }

    @Test
    void strongerUnitsMoveFirstAndArmiesTakeTurns() throws InterruptedException {
        battle(units(fighter("P weak", 6, 1), fighter("P strong", 6, 3)), false,
                units(fighter("C strong", 6, 2), fighter("C weak", 6, 1)), false);

        assertEquals(List.of("P strong", "C strong", "P weak", "C weak"), journal.subList(0, 4));
    }

    @Test
    void killedUnitLosesItsMove() throws InterruptedException {
        battle(units(fighter("P", 100, 10)), false,
                units(fighter("C1", 5, 9), fighter("C2", 100, 1)), false);

        assertEquals(List.of("P", "C2"), journal.subList(0, 2));
        assertFalse(journal.contains("C1"));
    }

    @Test
    void armyWithoutMovesWaitsForEnemy() throws InterruptedException {
        battle(units(fighter("P", 50, 1)), false,
                units(fighter("C3", 50, 1), fighter("C1", 50, 3), fighter("C2", 50, 2)), false);

        assertEquals(List.of("P", "C1", "C2", "C3", "P"), journal.subList(0, 5));
    }

    @Test
    void battleLastsSeveralRounds() throws InterruptedException {
        Unit player = fighter("P", 3, 1);
        Unit computer = fighter("C", 3, 1);

        battle(units(player), false, units(computer), false);

        assertEquals(List.of("P", "C", "P", "C", "P"), journal);
        assertTrue(player.isAlive());
        assertFalse(computer.isAlive());
    }

    @Test
    void severalUnitsDieInOneRound() throws InterruptedException {
        Unit first = fighter("C1", 5, 1);
        Unit second = fighter("C2", 5, 1);

        battle(units(fighter("P1", 10, 5), fighter("P2", 10, 5)), false, units(first, second), false);

        assertEquals(List.of("P1", "C2", "P2"), journal);
        assertFalse(first.isAlive());
        assertFalse(second.isAlive());
    }

    @Test
    void unitsWithoutTargetDoNotStopEnemy() throws InterruptedException {
        Unit player = fighter("P", 4, 1);

        battle(units(player), true, units(fighter("C", 10, 2)), false);

        assertEquals(List.of("P", "C", "P", "C"), journal);
        assertFalse(player.isAlive());
    }

    @Test
    void battleStopsWhenNobodyCanAttack() {
        assertTimeoutPreemptively(Duration.ofSeconds(2), () ->
                battle(units(fighter("P", 10, 1)), true, units(fighter("C", 10, 1)), true));

        assertEquals(List.of("P", "C"), journal);
        assertEquals(2, log.size());
        assertNull(log.get(0)[1]);
    }

    @Test
    void everyMoveIsLogged() throws InterruptedException {
        battle(units(fighter("P1", 8, 2), fighter("P2", 8, 3)), false,
                units(fighter("C1", 8, 1), fighter("C2", 8, 4)), false);

        assertEquals(journal.size(), log.size());
        for (int i = 0; i < log.size(); i++) {
            assertEquals(journal.get(i), log.get(i)[0].getName());
        }
    }

    @Test
    void loggerCanBeSetLikeInGame() throws Exception {
        SimulateBattleImpl simulator = new SimulateBattleImpl();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(simulator, printer);

        battle(simulator, units(fighter("P", 2, 1)), false, units(fighter("C", 1, 1)), false);

        assertEquals(1, log.size());
    }

    @Test
    void emptyArmyMeansNoBattle() throws InterruptedException {
        battle(units(fighter("P", 10, 1)), false, units(), false);

        assertTrue(journal.isEmpty());
        assertTrue(log.isEmpty());
    }

    @Test
    void bigArmiesAreSimulatedFast() {
        List<Unit> players = new ArrayList<>();
        List<Unit> computers = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            players.add(fighter("P" + i, 10, 1 + i % 5));
            computers.add(fighter("C" + i, 10, 1 + i % 4));
        }

        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> battle(players, false, computers, false));

        boolean playersAlive = players.stream().anyMatch(Unit::isAlive);
        boolean computersAlive = computers.stream().anyMatch(Unit::isAlive);
        assertTrue(playersAlive != computersAlive);
    }
}
