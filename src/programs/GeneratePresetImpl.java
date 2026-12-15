package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {

        List<Unit> types = new ArrayList<>(unitList);
        types.sort(Comparator
                .comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                .thenComparingDouble(u -> (double) u.getHealth() / u.getCost())
                .reversed());

        List<Unit> result = new ArrayList<>();
        int remaining = maxPoints;
        int totalPoints = 0;

        for (Unit type : types) {
            int cost = type.getCost();
            int canTake = Math.min(MAX_PER_TYPE, remaining / cost);

            for (int i = 0; i < canTake; i++) {
                result.add(copyUnit(type, i));
            }
            remaining -= canTake * cost;
            totalPoints += canTake * cost;

            if (remaining <= 0) break;
        }


        Army army = new Army(result);
        army.setPoints(totalPoints);
        return army;
    }


    private Unit copyUnit(Unit u, int index) {
        return new Unit(
                u.getName() + " " + (index + 1),
                u.getUnitType(),
                u.getHealth(),
                u.getBaseAttack(),
                u.getCost(),
                u.getAttackType(),
                u.getAttackBonuses() == null ? null : new HashMap<>(u.getAttackBonuses()),
                u.getDefenceBonuses() == null ? null : new HashMap<>(u.getDefenceBonuses()),
                0, 0
        );
    }
}