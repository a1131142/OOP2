import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class Client extends JFrame implements ActionListener {
    private final DataInputStream input;
    private final DataOutputStream output;
    private final JLabel statistics = new JLabel("擲骰子次數：0");
    private final JLabel display = new JLabel("請按下擲骰子", SwingConstants.CENTER);
    private final JButton button = new JButton("擲骰子");
    private int count;
    private int total;

    private Client(Socket socket) throws IOException {
        super("第 18 章骰子遊戲");
        input = new DataInputStream(socket.getInputStream());
        output = new DataOutputStream(socket.getOutputStream());
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("關閉連線時發生錯誤：" + e.getMessage());
                }
            }
        });
        setLocationByPlatform(true);
        display.setFont(new Font("Dialog", Font.PLAIN, 22));
        add(statistics, BorderLayout.NORTH);
        add(display, BorderLayout.CENTER);
        add(button, BorderLayout.SOUTH);
        button.addActionListener(this);
    }

    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", Server.PORT);
            Client client = new Client(socket);
            SwingUtilities.invokeLater(() -> client.setVisible(true));
        } catch (IOException e) {
            System.out.println("連線失敗，請先啟動 Server。" + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        button.setEnabled(false);
        button.setText("等待對手擲骰子");
        // 在背景等待 Socket 回覆，讓視窗仍能移動和重繪。
        new SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() throws IOException {
                output.writeByte(1);
                output.flush();
                return new int[] {input.readInt(), input.readInt(), input.readInt(),
                        input.readInt(), input.readInt()};
            }

            @Override
            protected void done() {
                try {
                    showResult(get());
                    button.setText("擲骰子");
                    button.setEnabled(true);
                } catch (InterruptedException | ExecutionException e) {
                    button.setText("連線中斷，請重新啟動遊戲");
                }
            }
        }.execute();
    }

    private void showResult(int[] data) {
        String result = data[4] == Server.WIN ? "玩家勝利"
                : data[4] == Server.LOSE ? "對手勝利" : "平手";
        display.setText("<html>玩家：" + diceText(data[0], data[1])
                + "<br>對手：" + diceText(data[2], data[3])
                + "<br><br>" + result + "</html>");
        count++;
        total += data[0] + data[1];
        statistics.setText(String.format("擲骰子次數：%d　總和：%d　每局平均：%.2f",
                count, total, (double) total / count));
    }

    private String diceText(int first, int second) {
        return first + "、" + second + (first == second ? "（豹子）" : "");
    }
}
