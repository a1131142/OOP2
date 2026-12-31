package Chapter18Ranking;

public class ServerTest {
    public static void main(String[] args) {
        check(1, 1, 5, 6, Server.WIN);
        check(5, 6, 1, 1, Server.LOSE);
        check(6, 6, 3, 3, Server.WIN);
        check(2, 2, 5, 5, Server.LOSE);
        check(4, 4, 4, 4, Server.DRAW);
        check(3, 4, 1, 2, Server.WIN);
        check(1, 5, 2, 4, Server.DRAW);
        System.out.println("7 項測試全部通過");
        testLeaderboard();
    }

    private static void testLeaderboard() {
        Leaderboard board = new Leaderboard();
        checkRanking(board, "目前沒有已完成的對局。");
        board.record("A", "B", Server.DRAW);
        checkRanking(board, "1. A　0 勝\n2. B　0 勝\n");
        board.record("A", "B", Server.LOSE);
        checkRanking(board, "1. B　1 勝\n2. A　0 勝\n");
        board.record("A", "C", Server.WIN);
        checkRanking(board, "1. A　1 勝\n2. B　1 勝\n3. C　0 勝\n");
        board.record("D", "C", Server.WIN);
        checkRanking(board, "1. A　1 勝\n2. B　1 勝\n3. D　1 勝\n");
        board.record("D", "A", Server.WIN);
        checkRanking(board, "1. D　2 勝\n2. A　1 勝\n3. B　1 勝\n");
        System.out.println("排行榜 6 項測試全部通過");
    }

    private static void checkRanking(Leaderboard board, String expected) {
        if (!board.topThree().equals(expected)) {
            throw new AssertionError(board.topThree());
        }
    }

    private static void check(int a, int b, int c, int d, int expected) {
        int actual = Server.compare(a, b, c, d);
        String result = actual == Server.WIN ? "玩家勝利"
                : actual == Server.LOSE ? "對手勝利" : "平手";
        System.out.printf("%d、%d 對 %d、%d：%s%n", a, b, c, d, result);
        if (actual != expected) {
            throw new AssertionError("勝負判定與預期不同");
        }
    }
}
