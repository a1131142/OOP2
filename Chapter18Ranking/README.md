# 第 18 章骰子遊戲｜第二項延伸挑戰：排行榜

這份作業依照題目截圖實作「伺服器用 HashMap 記錄每位玩家的勝場，新增 RANK 指令回傳前三名」。第一項挑戰的[豹子規則版本](../Chapter18Dice/)另存於原資料夾。排行榜版本沿用雙人對戰、豹子判定、個人統計和 TCP Socket 通訊。

## 啟動方式

使用 JDK 21。從 `Java` 工作區開啟 PowerShell，進入 `OOP2` 後執行下列指令。

```powershell
cd OOP2
javac -encoding UTF-8 Chapter18Ranking\*.java
java Chapter18Ranking.ServerTest
java Chapter18Ranking.Server
```

`ServerTest` 會執行七組勝負測試和六組排行榜測試。Server 啟動後，另開兩個 PowerShell 視窗，在同一個 `OOP2` 資料夾各執行一次。

```powershell
java Chapter18Ranking.Client
```

兩人各輸入不同的名稱，或直接用 `java Chapter18Ranking.Client 小明` 指定名稱。兩個版本都使用 `localhost:5000`，請先關閉另一個版本的 Server。

## 操作和排名

- 兩人各按一次「擲骰子」，Server 就會各擲兩顆骰子並判定勝負。只有一方擲出豹子時，豹子直接獲勝。雙方都是豹子時比單顆點數，雙方都沒有豹子時比總和。相同則平手。
- 每局結束後，Server 以玩家名稱為鍵，在 `HashMap<String, Integer>` 中累計勝場。勝者加一，平手雙方都不加。完成第一局後才列入榜單，零勝也會列入。
- 按「查看排行榜」會送出 `RANK`，Server 依勝場由多到少回傳最多三位玩家。沒有已完成的對局時會顯示提示。等待對手時也能查詢，查詢不會增加勝場。
- 題目未指定同勝場的順序。本版用 Java 的 `String.compareTo()` 按名稱排序，同勝場也只取前三人。
- 一位玩家離線時，這場對戰結束。關閉舊視窗後可重新啟動兩個 Client。Server 保留先前成績，同名玩家可繼續累計。按 Ctrl+C 停止 Server，重新啟動後勝場歸零。

## 程式分工與通訊

| 檔案 | 用途 |
| --- | --- |
| `Server.java` | 接收連線、處理指令、擲骰及結算每局 |
| `Leaderboard.java` | 依名稱記錄勝場，排序並取前三名 |
| `Client.java` | Swing 介面、玩家名稱、個人統計及查榜按鈕 |
| `ServerTest.java` | 固定點數和勝場的測試 |

Client 連線後用 `writeUTF()` 傳送名稱，Server 回傳空字串表示接受，否則回傳原因。名稱須為 1～30 個字的單行文字，同一場不能重名。

- `ROLL` 代表準備擲骰。兩人都送出後，Server 回傳 `RESULT` 和五個整數，依序為自己的兩顆點數、對手的兩顆點數及勝負結果。
- `RANK` 代表查詢排行榜。Server 只向查詢者回傳 `RANK` 和前三名文字。

[AI 對話與測試紀錄](AI_Conversation.md) · [心得](Reflection.md)
