# 骰子模擬器 2｜AI 對話紀錄

以下依本次提問、程式檢查和實際修改整理成問答。先前的對話截圖保留在 [AI 資料夾](AI/)，當時的程式仍使用 `frm`。

## 問一｜ActionListener 和 actionPerformed 如何配合？

**學生**　請根據實際程式碼分析事件監聽的執行流程。

**AI**　[Homework4.java](Homework4.java) 的類別宣告是 `Homework4 extends JFrame implements ActionListener`。它本身是視窗，也能接收按鈕事件。原版用 `btn.addActionListener(frm)` 登記視窗，現在用 `btn.addActionListener(this)` 登記正在建立的視窗。

按下「擲骰子」後，Swing 會呼叫這個視窗的 `actionPerformed(ActionEvent e)`。方法依序產生點數、累計統計、設定文字顏色，再更新兩個標籤。只有一顆按鈕，所以這裡不需要用 `e` 判斷來源。

## 問二｜點數、統計和畫面怎麼更新？

**學生**　Random 如何產生點數？次數、總和和平均值如何計算？GUI 怎麼排版？

**AI**　`nextInt(6)` 會產生 0 到 5 的整數，加 1 後就是 1 到 6。每次擲骰都執行以下程式。

```java
int dice = random.nextInt(6)+1;
count+=1;
total+=dice;
average = (double) total / count;
```

先把次數加一，第一次計算時分母就是 1。若兩次合計 7 點，整數除法會得到 3，先轉成 `double` 才會得到 3.5。畫面用 `String.format("%.2f", average)` 顯示到小數點後兩位。

視窗大小是 400 × 320。上方的 `lbl2` 用 HTML 換行顯示統計，中央的 `lbl` 用 60 點字顯示點數，下方放按鈕。程式用 `setForeground()` 設定點數顏色，1 為紅色，6 為綠色，其他為黑色。

## 問三｜AI 原先的建議漏了什麼？這次怎麼改？

**學生**　找出一至三個值得改善的地方，說明修改前後的差異及原因。

**AI**　上次建議用 `SwingUtilities.invokeLater()`，但沒有交代原版的 `static Homework4 frm = new Homework4();` 和靜態元件會在進入 `main()` 前建立。這次實際做了三項調整。

1. **建立視窗。** 原本由靜態欄位先建立視窗，再由 `main()` 設定畫面。現在把設定放進建構子，用 `SwingUtilities.invokeLater(() -> new Homework4().setVisible(true));` 讓 Swing 在事件執行緒建立和顯示視窗。
2. **元件與統計。** 原本是共用的 `static` 欄位。現在各視窗各自保存按鈕、標籤和統計值，並以 `this` 登記監聽者。假如日後建立兩個視窗，計數就能各自累加。
3. **隨機物件。** 原本每次進入 `actionPerformed()` 都會建立 `Random`。現在改成 `private final Random random = new Random();`，每個視窗建立一次，後續重複使用。

原始碼開頭的 AI 使用說明也已更新，交代這次的檢查與修改。

## 問四｜如何確認修改結果？

**學生**　請確認程式可以編譯，並列出實際測試結果。

**AI**　修改前後都以 JDK 21.0.12 編譯成功。兩版各啟動一次視窗，用作業資料夾外的暫時測試程式呼叫 `doClick(0)` 各 60 次。兩版都出現 1 到 6 的全部點數，每次的顏色、次數、總和和平均值都與預期一致。也核對了視窗大小及上、中、下三個元件的位置。
