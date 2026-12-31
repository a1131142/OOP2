# 第 18 章骰子遊戲與豹子規則

這是同一台電腦上兩人對戰的 Java Swing 遊戲。每位玩家按一次「擲骰子」，Server 就會在兩人都按下後各擲兩顆骰子，判定勝負並透過 TCP Socket 回傳結果。

工作區原有的 `Homework4` 是單人骰子統計程式。這份作業沿用按鈕、事件監聽與統計方式，另外建立雙人連線版本。

## 豹子規則

1. 同一位玩家的兩顆骰子點數相同就是豹子。
2. 只有一方是豹子時，豹子直接獲勝。例如 1、1 勝過 5、6。
3. 雙方都是豹子時，比較單顆點數。例如 6、6 勝過 3、3。
4. 雙方都沒有豹子時，比較兩顆骰子的總和。
5. 比較結果相同就顯示平手，雙方可以繼續下一局。

## 編譯與啟動

需要 JDK，已用 JDK 21 測試。以下指令從 `Java` 工作區的 PowerShell 執行。

```powershell
cd OOP2\Chapter18Dice
javac -encoding UTF-8 Server.java Client.java ServerTest.java
java ServerTest
java Server
```

看到 Server 等待連線後，另外開兩個 PowerShell 視窗，分別在同一個 `Chapter18Dice` 資料夾執行一次。

```powershell
java Client
```

兩個 Client 都連到 `localhost:5000`。先按的玩家會看到「等待對手擲骰子」。兩人都按下後，視窗會顯示雙方點數、豹子標示及勝負。每個視窗的統計只計算自己的骰子，次數以局為單位，每局平均為累計點數除以局數。

結束時關閉兩個 Client 視窗。重新開始時，先啟動 Server，再啟動兩個 Client。

## 程式分工

- `Server.java` 接收兩人的擲骰請求，產生四個隨機點數，呼叫 `compare()` 判定勝負。
- `Client.java` 透過 `ActionListener` 處理按鈕事件，用 `SwingWorker` 在背景等待結果，再更新畫面。
- `ServerTest.java` 用七組固定點數測試 `Server.compare()`。結果不符合預期時會拋出 `AssertionError`。

每局每個 Client 傳送一個值為 1 的位元組。Server 依序回傳五個整數，分別是自己的兩顆骰子、對手的兩顆骰子和自己的勝負結果。1 代表勝利，-1 代表落敗，0 代表平手。

## 執行畫面與 AI 協助紀錄

以下兩張遊戲圖擷取自實際連線的 Swing 視窗。第一局雙方總和都是 7，結果平手。第二局玩家二擲出 3、3，雖然總和只有 6，仍以豹子勝過玩家一的 2、5。

![玩家一已按下按鈕，等待玩家二擲骰子](screenshots/02-Waiting.png)

![兩個 Client 顯示第二局結果，3、3 的豹子勝過 2、5](screenshots/03-Doubles.png)

以下圖片由實際程式輸出及對話文字排版而成。

- [七組固定點數測試結果](screenshots/01-ServerTest.png)
- [Server 連線與兩局結果](screenshots/04-Server.png)
- [AI 對話原文節錄](screenshots/05-AI-Excerpt.png) 與 [AI 協助紀錄](AI_Application.md)
