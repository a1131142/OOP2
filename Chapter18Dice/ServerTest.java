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
