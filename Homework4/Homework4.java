// 原版未使用 AI，本次由 AI 協助檢查及修改。

package OOP2.Homework4;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;


public class Homework4 extends JFrame implements ActionListener{

    private final JLabel lbl = new JLabel("-");
    private final JButton btn = new JButton("擲骰子");
    private final JLabel lbl2 = new JLabel("顯示統計資料");
    private final Random random = new Random();
    private int count = 0;
    private int total = 0;
    private double average = 0;

    public Homework4() {
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 元件加入視窗
        add(lbl2, BorderLayout.NORTH);
        add(lbl, BorderLayout.CENTER);
        add(btn, BorderLayout.SOUTH);

        lbl.setHorizontalAlignment(JLabel.CENTER);
        lbl.setFont(new Font("Arial", Font.PLAIN, 60));

        // 由目前的視窗監聽按鈕事件。
        btn.addActionListener(this);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Homework4().setVisible(true));
    }

    @Override
    public void actionPerformed(ActionEvent e){
        int dice = random.nextInt(6)+1;

        count+=1;
        total+=dice;
        average = (double) total / count;

        if (dice == 1) {
            lbl.setForeground(Color.RED);
        } else if (dice == 6) {
            lbl.setForeground(Color.GREEN);
        } else {
            lbl.setForeground(Color.BLACK);
        }
        lbl.setText(String.valueOf(dice));

        lbl2.setText(
        "<html>" +
        "擲骰子次數: " + count + "<br>" +
        "骰子點數總和: " + total + "<br>" +
        "骰子點數平均值: " + String.format("%.2f", average) +
        "</html>"
        );
    }
    
}
