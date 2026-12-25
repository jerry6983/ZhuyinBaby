# 柴柴ㄅㄆㄇ

給三歲左右小朋友認識 37 個注音的原生 Android App（Kotlin + Jetpack Compose）。不連網、沒有廣告、不收集資料。

每個注音的流程：看圖聽聲音 → 點三下 → 跟著唸 → 手指塗色 → 二選一找一找 → 餵柴柴 → 拿貼紙。

- `Zy.kt`：37 個注音、例詞、教學順序、容易混淆的組合、出題邏輯（有單元測試）
- `Lesson.kt`：上課的四個步驟
- `Screens.kt`：首頁、全部注音、貼紙簿、睡覺、家長設定
- `Sound.kt`：女聲、音效、背景音樂
- `assets/voice`：aNN 單獨唸、bNN 例詞（NN 是ㄅㄆㄇ順序）。`tools/voice` 是把 ZhuyinQuest 的曉臻音檔修成一聲、拉長的程式
- 外觀是 GPT 設計的 A 款「柴柴的繪本」，顏色和共用元件（紙牌 Tile、山丘場景 Scene）都在 `Ui.kt`
- 新增中文字後執行 `python3 tools/make_font.py`

推上 main 會自動編譯，APK 在 Releases。
