package Chapter18Ranking;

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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class Client extends JFrame implements ActionListener {
    private final DataInputStream input;
    private final DataOutputStream output;
    private final JLabel statistics = new JLabel("擲骰子次數：0");
    private final JLabel display = new JLabel("請按下擲骰子", SwingConstants.CENTER);
    private final JButton button = new JButton("擲骰子");
    private final JButton viewRanking = new JButton("查看排行榜");
    private int count;
    private int total;

    private Client(Socket socket, String name) throws IOException {
        super("第 18 章骰子遊戲 - " + name);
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
        viewRanking.addActionListener(event -> {
            viewRanking.setEnabled(false);
            send("RANK");
        });
        JPanel buttons = new JPanel();
        buttons.add(button);
        buttons.add(viewRanking);
        add(buttons, BorderLayout.SOUTH);
        button.addActionListener(this);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String name = args.length > 0 ? args[0] : JOptionPane.showInputDialog("請輸入玩家名稱");
            if (name != null && !name.isBlank()) {
                connect(name.strip());
            }
        });
    }

    private static void connect(String name) {
        new SwingWorker<Socket, Void>() {
            @Override
            protected Socket doInBackground() throws IOException {
                Socket socket = new Socket("localhost", Server.PORT);
                try {
                    DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                    DataInputStream in = new DataInputStream(socket.getInputStream());
                    out.writeUTF(name);
                    out.flush();
                    String error = in.readUTF();
                    if (!error.isEmpty()) {
                        throw new IOException(error);
                    }
                    return socket;
                } catch (IOException e) {
                    socket.close();
                    throw e;
                }
            }

            @Override
            protected void done() {
                try {
                    Client client = new Client(get(), name);
                    client.setVisible(true);
                    new Thread(client::receive).start();
                } catch (InterruptedException | ExecutionException | IOException e) {
                    JOptionPane.showMessageDialog(null, "無法加入遊戲：" + e.getMessage());
                }
            }
        }.execute();
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        button.setEnabled(false);
        button.setText("等待對手擲骰子");
        send("ROLL");
    }

    private void send(String command) {
        try {
            output.writeUTF(command);
            output.flush();
        } catch (IOException e) {
            disconnected();
        }
    }

    // 只用一個背景執行緒讀取 Socket，依照訊息種類更新畫面。
    private void receive() {
        try {
            while (true) {
                String type = input.readUTF();
                if ("RANK".equals(type)) {
                    String ranking = input.readUTF();
                    SwingUtilities.invokeLater(() -> {
                        viewRanking.setEnabled(true);
                        JOptionPane.showMessageDialog(this, ranking, "排行榜前三名", JOptionPane.PLAIN_MESSAGE);
                    });
                } else if ("RESULT".equals(type)) {
                    int[] result = {input.readInt(), input.readInt(), input.readInt(),
                            input.readInt(), input.readInt()};
                    SwingUtilities.invokeLater(() -> showResult(result));
                } else {
                    throw new IOException("未知的回覆");
                }
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(this::disconnected);
        }
    }

    private void disconnected() {
        button.setEnabled(false);
        viewRanking.setEnabled(false);
        button.setText("連線中斷，請重新啟動遊戲");
    }

    private void showResult(int[] data) {
        button.setText("擲骰子");
        button.setEnabled(true);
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
