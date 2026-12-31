package Chapter18Ranking;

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

    private final Leaderboard board = new Leaderboard();
    private final Random random = new Random();
    private Player first;
    private Player second;

    public static void main(String[] args) {
        Server game = new Server();
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Server 已啟動，等待兩位玩家連線。");
            while (true) {
                new Thread(game.new Player(server.accept())).start();
            }
        } catch (IOException e) {
            System.out.println("Server 無法繼續執行：" + e.getMessage());
        }
    }

    // 各自讀取兩位玩家的指令，等待對手擲骰時仍能處理 RANK。
    private class Player implements Runnable {
        final Socket socket;
        DataOutputStream output;
        String name;
        boolean ready;

        Player(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (Socket connection = socket) {
                DataInputStream input = new DataInputStream(connection.getInputStream());
                output = new DataOutputStream(connection.getOutputStream());
                name = input.readUTF().strip();
                if (!join(this)) {
                    return;
                }
                while (true) {
                    handle(this, input.readUTF());
                }
            } catch (IOException e) {
                System.out.println("連線結束：" + name);
            } finally {
                leave(this);
            }
        }
    }

    private synchronized boolean join(Player player) throws IOException {
        String error = "";
        if (player.name.isBlank() || player.name.length() > 30 || player.name.matches(".*[\\r\\n].*")) {
            error = "請輸入 1 到 30 個字的單行名稱。";
        } else if (second != null) {
            error = "已有兩位玩家正在對戰。";
        } else if (first != null && first.name.equals(player.name)) {
            error = "請使用與對手不同的名稱。";
        }
        player.output.writeUTF(error);
        player.output.flush();
        if (!error.isEmpty()) {
            return false;
        }
        if (first == null) {
            first = player;
        } else {
            second = player;
        }
        System.out.println(player.name + " 已連線。");
        return true;
    }

    private synchronized void leave(Player player) {
        if (player != first && player != second) {
            return;
        }
        Player opponent = player == first ? second : first;
        first = null;
        second = null;
        if (opponent != null) {
            try {
                opponent.socket.close();
            } catch (IOException e) {
                System.out.println("關閉連線失敗：" + e.getMessage());
            }
        }
        System.out.println("等待下一場對戰。");
    }

    // 同步處理指令，避免兩個執行緒重複結算同一局。
    private synchronized void handle(Player player, String command) throws IOException {
        if (player != first && player != second) {
            return;
        }
        if ("RANK".equals(command)) {
            player.output.writeUTF("RANK");
            player.output.writeUTF(board.topThree());
            player.output.flush();
            return;
        }
        if (!"ROLL".equals(command)) {
            throw new IOException("未知指令");
        }
        player.ready = true;
        if (second == null || !first.ready || !second.ready) {
            return;
        }
        first.ready = false;
        second.ready = false;
        int a = random.nextInt(6) + 1;
        int b = random.nextInt(6) + 1;
        int c = random.nextInt(6) + 1;
        int d = random.nextInt(6) + 1;
        int result = compare(a, b, c, d);
        board.record(first.name, second.name, result);
        sendResult(first.output, a, b, c, d, result);
        sendResult(second.output, c, d, a, b, -result);
        System.out.printf("%s %d、%d　%s %d、%d　%s%n", first.name, a, b, second.name, c, d,
                result == DRAW ? "平手" : (result == WIN ? first.name : second.name) + " 勝利");
    }

    private static void sendResult(DataOutputStream out, int a, int b, int c, int d,
                                   int result) throws IOException {
        out.writeUTF("RESULT");
        out.writeInt(a);
        out.writeInt(b);
        out.writeInt(c);
        out.writeInt(d);
        out.writeInt(result);
        out.flush();
    }
}
