package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int sx = attackUnit.getxCoordinate();
        int sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate();
        int ty = targetUnit.getyCoordinate();

        if (sx == tx && sy == ty) {
            return List.of(new Edge(sx, sy));
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList != null) {
            for (Unit u : existingUnitList) {
                if (u == null || !u.isAlive()) continue;
                if (u == attackUnit || u == targetUnit) continue;
                int x = u.getxCoordinate();
                int y = u.getyCoordinate();
                if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT) {
                    blocked[x][y] = true;
                }
            }
        }

        double[][] gScore = new double[WIDTH][HEIGHT];
        for (double[] row : gScore) Arrays.fill(row, Double.POSITIVE_INFINITY);
        gScore[sx][sy] = 0;

        int[][] cameFrom = new int[WIDTH][HEIGHT];
        for (int[] row : cameFrom) Arrays.fill(row, -1);

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        open.add(new Node(sx, sy, 0, heuristic(sx, sy, tx, ty)));

        boolean[][] closed = new boolean[WIDTH][HEIGHT];

        while (!open.isEmpty()) {
            Node cur = open.poll();
            if (closed[cur.x][cur.y]) continue;
            closed[cur.x][cur.y] = true;

            if (cur.x == tx && cur.y == ty) {
                return reconstructPath(cameFrom, tx, ty);
            }

            for (int[] d : DIRS) {
                int nx = cur.x + d[0];
                int ny = cur.y + d[1];
                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT) continue;
                if (blocked[nx][ny] || closed[nx][ny]) continue;
                if (d[0] != 0 && d[1] != 0) {
                    boolean orth1 = blocked[cur.x + d[0]][cur.y];
                    boolean orth2 = blocked[cur.x][cur.y + d[1]];
                    if (orth1 && orth2) continue;
                }

                double step = (d[0] != 0 && d[1] != 0) ? Math.sqrt(2) : 1.0;
                double tentativeG = gScore[cur.x][cur.y] + step;

                if (tentativeG < gScore[nx][ny]) {
                    gScore[nx][ny] = tentativeG;
                    cameFrom[nx][ny] = cur.x * HEIGHT + cur.y;
                    open.add(new Node(nx, ny, tentativeG, tentativeG + heuristic(nx, ny, tx, ty)));
                }
            }
        }

        return Collections.emptyList();
    }

    private double heuristic(int x, int y, int tx, int ty) {
        int dx = Math.abs(x - tx);
        int dy = Math.abs(y - ty);
        return Math.max(dx, dy) + (Math.sqrt(2) - 1) * Math.min(dx, dy);
    }

    private List<Edge> reconstructPath(int[][] cameFrom, int tx, int ty) {
        List<Edge> path = new ArrayList<>();
        int cx = tx, cy = ty;
        while (cameFrom[cx][cy] != -1) {
            path.add(new Edge(cx, cy));
            int packed = cameFrom[cx][cy];
            cx = packed / HEIGHT;
            cy = packed % HEIGHT;
        }
        path.add(new Edge(cx, cy));
        Collections.reverse(path);
        return path;
    }

    private static class Node {
        int x, y;
        double g, f;
        Node(int x, int y, double g, double f) {
            this.x = x; this.y = y; this.g = g; this.f = f;
        }
    }
}