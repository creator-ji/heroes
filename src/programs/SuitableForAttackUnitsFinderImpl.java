package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();

        if (unitsByRow == null) return result;

        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) continue;

            if (isLeftArmyTarget) {

                for (Unit u : row) {
                    if (u != null) {
                        result.add(u);
                        break;
                    }
                }
            } else {

                for (int i = row.size() - 1; i >= 0; i--) {
                    Unit u = row.get(i);
                    if (u != null) {
                        result.add(u);
                        break;
                    }
                }
            }
        }

        return result;
    }
}