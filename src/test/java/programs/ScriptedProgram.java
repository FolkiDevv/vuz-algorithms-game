package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.util.GameSpeedUtil;

import java.util.List;

final class ScriptedProgram extends Program {

    private final List<String> journal;
    private int cursor;

    ScriptedProgram(Unit unit, Army allyArmy, Army enemyArmy, List<String> journal) {
        super(unit, allyArmy, enemyArmy, new GameSpeedUtil(0));
        this.journal = journal;
    }

    @Override
    public Unit attack() {
        journal.add(unit.getName());
        List<Unit> enemies = enemyArmy.getUnits();
        while (cursor < enemies.size() && !enemies.get(cursor).isAlive()) {
            cursor++;
        }
        if (cursor == enemies.size()) {
            return null;
        }
        Unit target = enemies.get(cursor);
        target.setHealth(target.getHealth() - unit.getBaseAttack());
        if (target.getHealth() <= 0) {
            target.setAlive(false);
        }
        return target;
    }
}
