package Chapter18Ranking;

import java.util.ArrayList;
import java.util.HashMap;

class Leaderboard {
    private final HashMap<String, Integer> wins = new HashMap<>();

    void record(String first, String second, int result) {
        // 完成一局才登記玩家，平手時雙方都不加勝場。
        wins.putIfAbsent(first, 0);
        wins.putIfAbsent(second, 0);
        if (result == Server.WIN) {
            wins.put(first, wins.get(first) + 1);
        } else if (result == Server.LOSE) {
            wins.put(second, wins.get(second) + 1);
        }
    }

    String topThree() {
        if (wins.isEmpty()) {
            return "目前沒有已完成的對局。";
        }

        // 勝場由多到少，同勝場依名稱排序，讓前三名的順序固定。
        ArrayList<String> names = new ArrayList<>(wins.keySet());
        names.sort((a, b) -> {
            int order = Integer.compare(wins.get(b), wins.get(a));
            return order != 0 ? order : a.compareTo(b);
        });

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < Math.min(3, names.size()); i++) {
            String name = names.get(i);
            text.append(i + 1).append(". ").append(name)
                    .append("　").append(wins.get(name)).append(" 勝\n");
        }
        return text.toString();
    }
}
