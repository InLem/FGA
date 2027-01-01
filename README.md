## 此 Fork 的自訂功能

本專案以 Fate-Grand-Automata/FGA 為基礎，另外加入以下自訂功能。相關功能以此 Fork 提供的 CI 預覽版為準；CI 預覽版不是官方正式版。

### 1. MacroDroid Webhook 通知

可將 FGA 的任務事件透過 HTTPS Webhook 傳送給 MacroDroid，方便建立手機通知或其他自動化。

**設定方式**

1. 在 MacroDroid 建立可接收 Webhook 的觸發器，取得 Webhook URL。
2. 開啟 FGA 的「設定 → Webhook」。
3. 貼上 MacroDroid 提供的 HTTPS URL。
4. 開啟 Webhook 通知；可按「測試」確認連線。
5. 「設備名稱」可自行修改；留白時會自動使用手機製造商與型號。

FGA 會以 GET 請求呼叫 URL，並自動附加以下兩個 Query Parameters：

| 參數 | 內容 |
| --- | --- |
| `vol1` | 設備名稱。預設自動偵測手機製造商與型號，也可以在 FGA 設定中自訂。 |
| `vol2` | FGA 自動產生的事件通知文字，不需要也不能在 FGA 中手動輸入。 |

例如，MacroDroid 可從收到的 Webhook 觸發資料中讀取 `vol1` 與 `vol2`，再將設備名稱及通知內容用於後續動作。請直接填入 MacroDroid 提供的 Webhook URL；FGA 會負責附加參數，不需要自行在 URL 後面加入 `vol1` 或 `vol2`。

**通知事件**

- 任務正常完成。
- 已完成至少一場任務後，AP 不足並開始等待恢復。
- 道具或庫存已滿。
- 遊戲畫面辨識或截圖發生問題。
- 發生未預期錯誤，或任務無法啟動。
- 找不到指定的指令卡、寶具或技能，或指定技能因冷卻／遊戲條件而無法使用時，停止任務並說明原因。

若一開始 AP 就不足、尚未完成任何一場任務，FGA 不會因此發送 AP 恢復通知；等待期間也不會每隔一段時間重複發送相同通知。

使用者手動停止、暫停或繼續任務不會發送 Webhook。Webhook 傳送失敗也不會中斷或改變 FGA 的自動化流程。

> 注意：Webhook URL 請妥善保管，不要公開分享。此功能目前使用 HTTPS，連線逾時設定為 10 秒。

### 2. 指定指令卡／技能不可用時停止

當腳本指定的寶具、指令卡或技能無法辨識或不可使用時，FGA 會停止目前任務並顯示原因；若已設定並啟用 Webhook，也會傳送通知。FGA 不會自行改選其他卡片或略過指定技能繼續執行。

---

以上是此 Fork 的額外修改。以下保留上游 FGA 專案原有的介紹與使用說明。

---

# Fate/Grand Automata

[![CI](https://github.com/Fate-Grand-Automata/FGA/actions/workflows/ci.yml/badge.svg)](https://github.com/Fate-Grand-Automata/FGA/actions/workflows/ci.yml)

[![Discord Banner 2](https://discordapp.com/api/guilds/1117873862500163684/widget.png?style=banner2)](https://tinyurl.com/2z2d6wuz)

Auto-battle app for FGO (Android 7 or later, no need for root on phones).

Download from our [website](https://fate-grand-automata.github.io)

This is a **Kotlin** port of [FGO-Lua][FGOLua] as an Android app with UI for configuration and without a time-limit on use.  
It doesn't tamper with the game in anyway and works by looking at the screen and tapping things just like a normal user would do.  
It's not made to do the story for you, but to automate the mundane farming.

Having Trouble? See the [Troubleshooting Guide](https://github.com/Fate-Grand-Automata/FGA/wiki/Troubleshooting) first.

## Video Guide by @reconman

[![Watch the video guide](https://img.youtube.com/vi/JOwupZ4W8AQ/sddefault.jpg)](https://youtu.be/JOwupZ4W8AQ)

## How to Use?

1. Install from the link given above and launch the app.
2. Click on `Start Service` and give all the permissions it asks for.
3. Open FGO. Now, you can see a button with play icon on it floating on screen.
4. Go to the node you want to farm.
5. Press Play to start. The same button can be pressed to pause/stop later.

Check the [Troubleshooting Guide](https://github.com/Fate-Grand-Automata/FGA/wiki/Troubleshooting) first if you face any problems.

## How to make/use images of Servant/CE/Friend?

See the wiki page for [Support Image Maker](https://github.com/Fate-Grand-Automata/FGA/wiki/Support-Image-Maker).

## What about other scripts like Lottery and Friend Gacha?

When you click on the PLAY button, the app detects which script can be run on the current screen and presents it to you.

## How does it work?

This is a native Android app written in Kotlin.
We use [OpenCV](https://opencv.org/) for image recognition,
[Media Projection](https://developer.android.com/reference/android/media/projection/MediaProjection) for taking screenshots
and [Accessibility Service](https://developer.android.com/guide/topics/ui/accessibility) for clicking/swiping.

## Contributing

If you want to contribute, read the [Contribution Guide](CONTRIBUTING.md).

## Acknowledgements

- [FGO-Lua][FGOLua] developers are the real deal. Without them this app won't exist.
- The icons are from https://materialdesignicons.com/

[FGOLua]: https://github.com/29988122/Fate-Grand-Order_Lua

## Like the project? Want to support us?

<a href='https://ko-fi.com/W7W0F7D9T' target='_blank'><img height='36' style='border:0px;height:36px;' src='https://storage.ko-fi.com/cdn/kofi2.png?v=3' border='0' alt='Buy Me a Coffee at ko-fi.com' /></a>

Code/doc contributions are surely welcome!

Translations should be edited via https://poeditor.com/join/project/67PXOyBGI0
