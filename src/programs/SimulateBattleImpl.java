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

        int playerAlive = countAlive(playerUnits);
        int computerAlive = countAlive(computerUnits);

        while (playerAlive > 0 && computerAlive > 0) {
            playerUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
            computerUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            List<Unit> queue = buildQueue(playerUnits, computerUnits);

            for (Unit unit : queue) {
                if (!unit.isAlive()) continue;

                Unit target = unit.getProgram().attack();
                if (target != null) {
                    printBattleLog.printBattleLog(unit, target);
                    if (!target.isAlive()) {
                        if (playerUnits.contains(target)) playerAlive--;
                        else computerAlive--;
                    }
                }

                if (playerAlive == 0 || computerAlive == 0) break;
            }

            playerUnits.removeIf(u -> !u.isAlive());
            computerUnits.removeIf(u -> !u.isAlive());
        }
    }

    private List<Unit> buildQueue(List<Unit> player, List<Unit> computer) {
        List<Unit> queue = new ArrayList<>(player.size() + computer.size());
        int max = Math.max(player.size(), computer.size());
        for (int i = 0; i < max; i++) {
            if (i < player.size()) queue.add(player.get(i));
            if (i < computer.size()) queue.add(computer.get(i));
        }
        return queue;
    }

    private int countAlive(List<Unit> units) {
        int c = 0;
        for (Unit u : units) if (u.isAlive()) c++;
        return c;
    }
}