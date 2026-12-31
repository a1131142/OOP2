import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

public class Server {
    static final int PORT = 5000;
    static final int WIN = 1;
    static final int LOSE = -1;
    static final int DRAW = 0;

    static int compare(int a, int b, int c, int d) {
        // 同一方的兩顆骰子點數相同就是豹子。
        boolean playerDouble = a == b;
        boolean opponentDouble = c == d;

        // 只有一方是豹子時，直接判定豹子勝利，不看總和。
        if (playerDouble && !opponentDouble) {
            return WIN;
        } else if (!playerDouble && opponentDouble) {
            return LOSE;
        }

        // 雙方都是豹子時比較單顆點數，雙方都不是豹子時比較總和。
        int playerScore = playerDouble ? a : a + b;
        int opponentScore = opponentDouble ? c : c + d;
        if (playerScore > opponentScore) {
            return WIN;
        } else if (playerScore < opponentScore) {
            return LOSE;
        }
        return DRAW;
    }

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Server 已啟動，等待兩位玩家連線。");
            try (Socket first = server.accept(); Socket second = server.accept()) {
                System.out.println("兩位玩家已連線。");
                play(first, second);
                System.out.println("玩家已離線，遊戲結束。");
            }
        } catch (IOException e) {
            System.out.println("連線結束：" + e.getMessage());
        }
    }

    private static void play(Socket first, Socket second) throws IOException {
        DataInputStream in1 = new DataInputStream(first.getInputStream());
        DataInputStream in2 = new DataInputStream(second.getInputStream());
        DataOutputStream out1 = new DataOutputStream(first.getOutputStream());
        DataOutputStream out2 = new DataOutputStream(second.getOutputStream());
        Random random = new Random();

        // 每局等兩位玩家都按下按鈕，再由 Server 擲骰和判定勝負。
        while (in1.read() == 1 && in2.read() == 1) {
            int a = random.nextInt(6) + 1;
            int b = random.nextInt(6) + 1;
            int c = random.nextInt(6) + 1;
            int d = random.nextInt(6) + 1;
            int result = compare(a, b, c, d);
            sendResult(out1, a, b, c, d, result);
            sendResult(out2, c, d, a, b, -result);
            System.out.printf("玩家一 %d、%d　玩家二 %d、%d　%s%n",
                    a, b, c, d, result == DRAW ? "平手" : result == WIN ? "玩家一勝利" : "玩家二勝利");
        }
    }

    private static void sendResult(DataOutputStream out, int a, int b, int c, int d,
                                   int result) throws IOException {
        out.writeInt(a);
        out.writeInt(b);
        out.writeInt(c);
        out.writeInt(d);
        out.writeInt(result);
        out.flush();
    }
}
