package programs;

import com.battle.heroes.army.Unit;

import java.util.HashMap;

final class TestUnits {

    private TestUnits() {
    }

    static Unit unit(String name, int health, int attack, int cost, int x, int y) {
        Unit unit = new Unit(name, name, health, attack, cost, "Close combat",
                new HashMap<>(), new HashMap<>(), x, y);
        unit.setAlive(true);
        return unit;
    }

    static Unit at(int x, int y) {
        return unit("Unit " + x + ":" + y, 10, 1, 10, x, y);
    }

    static Unit deadAt(int x, int y) {
        Unit unit = at(x, y);
        unit.setAlive(false);
        return unit;
    }

    static Unit fighter(String name, int health, int attack) {
        return unit(name, health, attack, 10, 0, 0);
    }
}
