package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerUnits = new ArrayList<>(computerArmy.getUnits());

        while (hasAlive(playerUnits) && hasAlive(computerUnits)) {

            List<Unit> queue = new ArrayList<>();
            for (Unit u : playerUnits) if (u.isAlive()) queue.add(u);
            for (Unit u : computerUnits) if (u.isAlive()) queue.add(u);
            queue.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            for (Unit unit : queue) {
                if (!unit.isAlive()) continue; // умер до своего хода — пропускаем

                Unit target = unit.getProgram().attack();
                if (target != null) {
                    printBattleLog.printBattleLog(unit, target);
                }


                if (!hasAlive(playerUnits) || !hasAlive(computerUnits)) break;
            }

            playerUnits.removeIf(u -> !u.isAlive());
            computerUnits.removeIf(u -> !u.isAlive());
        }
    }

    private boolean hasAlive(List<Unit> units) {
        for (Unit u : units) {
            if (u.isAlive()) return true;
        }
        return false;
    }
}