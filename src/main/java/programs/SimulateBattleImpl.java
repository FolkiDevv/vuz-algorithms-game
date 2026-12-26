package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {

    private static final Comparator<Unit> BY_ATTACK_DESC = Comparator.comparingInt(Unit::getBaseAttack).reversed();

    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
    }

    public SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        Squad player = new Squad(playerArmy);
        Squad computer = new Squad(computerArmy);
        int round = 0;
        while (player.hasAlive() && computer.hasAlive()) {
            round++;
            player.startRound();
            computer.startRound();
            boolean anyHit = playRound(player, computer);
            System.out.println("Round " + round + " is over. Player units: " + player.aliveCount()
                    + ", computer units: " + computer.aliveCount());
            if (!anyHit) {
                System.out.println("No unit can reach an enemy, battle is stopped");
                break;
            }
        }
        System.out.println("Battle is over!");
    }

    private boolean playRound(Squad player, Squad computer) throws InterruptedException {
        boolean anyHit = false;
        boolean playerTurn = true;
        while (player.hasAlive() && computer.hasAlive()) {
            Squad attackers = playerTurn ? player : computer;
            if (!attackers.hasNextMove()) {
                attackers = playerTurn ? computer : player;
                if (!attackers.hasNextMove()) {
                    break;
                }
            }
            Squad defenders = attackers == player ? computer : player;
            Unit unit = attackers.nextMove();
            Unit target = unit.getProgram().attack();
            if (printBattleLog != null) {
                printBattleLog.printBattleLog(unit, target);
            }
            if (target != null) {
                anyHit = true;
                defenders.registerHit(target);
            }
            playerTurn = attackers != player;
        }
        return anyHit;
    }

    private static final class Squad {

        private final List<Unit> queue = new ArrayList<>();
        private final Set<Unit> alive = Collections.newSetFromMap(new IdentityHashMap<>());
        private int cursor;

        private Squad(Army army) {
            if (army == null || army.getUnits() == null) {
                return;
            }
            for (Unit unit : army.getUnits()) {
                if (unit != null && unit.isAlive()) {
                    queue.add(unit);
                    alive.add(unit);
                }
            }
        }

        private void startRound() {
            queue.removeIf(unit -> !unit.isAlive());
            alive.removeIf(unit -> !unit.isAlive());
            queue.sort(BY_ATTACK_DESC);
            cursor = 0;
        }

        private boolean hasAlive() {
            return !alive.isEmpty();
        }

        private int aliveCount() {
            return alive.size();
        }

        private boolean hasNextMove() {
            while (cursor < queue.size() && !queue.get(cursor).isAlive()) {
                cursor++;
            }
            return cursor < queue.size();
        }

        private Unit nextMove() {
            return queue.get(cursor++);
        }

        private void registerHit(Unit target) {
            if (!target.isAlive()) {
                alive.remove(target);
            }
        }
    }
}
