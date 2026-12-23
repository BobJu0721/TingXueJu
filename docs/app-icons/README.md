# 聽雪居 App 圖示庫

15 款圖示，依「聽雪居」這個名字設計。挑喜歡的用，不用的資料夾直接刪掉即可。

![15 款圖示總覽](preview.png)

| 編號 | 圓角 | 圓形 | 名稱 | 說明 | 資料夾 |
|---|---|---|---|---|---|
| 1 | <img src="01-xueyan/icon-rounded.svg" width="72" height="72" alt="雪簷"> | <img src="01-xueyan/icon-round.svg" width="40" height="40" alt="雪簷（圓形）"> | **雪簷** | 厚雪壓著屋簷，窗裡還亮著燈 | [`01-xueyan`](01-xueyan) |
| 2 | <img src="02-xuezi/icon-rounded.svg" width="72" height="72" alt="雪字"> | <img src="02-xuezi/icon-round.svg" width="40" height="40" alt="雪字（圓形）"> | **雪字** | 「雪」字裡的四點，化成正在落下的雪 | [`02-xuezi`](02-xuezi) |
| 3 | <img src="03-baihu/icon-rounded.svg" width="72" height="72" alt="白狐"> | <img src="03-baihu/icon-round.svg" width="40" height="40" alt="白狐（圓形）"> | **白狐** | 閉著眼的白狐，豎起耳朵聽雪 | [`03-baihu`](03-baihu) |
| 4 | <img src="04-fengling/icon-rounded.svg" width="72" height="72" alt="風鈴"> | <img src="04-fengling/icon-round.svg" width="40" height="40" alt="風鈴（圓形）"> | **風鈴** | 簷下的風鈴，風雪一來就有聲音 | [`04-fengling`](04-fengling) |
| 5 | <img src="05-xuejian/icon-rounded.svg" width="72" height="72" alt="雪見燈"> | <img src="05-xuejian/icon-round.svg" width="40" height="40" alt="雪見燈（圓形）"> | **雪見燈** | 日式庭園裡專為賞雪而立的石燈籠 | [`05-xuejian`](05-xuejian) |
| 6 | <img src="06-yegui/icon-rounded.svg" width="72" height="72" alt="夜歸"> | <img src="06-yegui/icon-round.svg" width="40" height="40" alt="夜歸（圓形）"> | **夜歸** | 戴著斗笠的人，提燈走在雪夜裡 | [`06-yegui`](06-yegui) |
| 7 | <img src="07-yuechuang/icon-rounded.svg" width="72" height="72" alt="月窗"> | <img src="07-yuechuang/icon-round.svg" width="40" height="40" alt="月窗（圓形）"> | **月窗** | 圓窗框住一枝雪中的紅梅 | [`07-yuechuang`](07-yuechuang) |
| 8 | <img src="08-xuejing/icon-rounded.svg" width="72" height="72" alt="雪徑"> | <img src="08-xuejing/icon-round.svg" width="40" height="40" alt="雪徑（圓形）"> | **雪徑** | 一串腳印，通向雪地裡唯一的屋子 | [`08-xuejing`](08-xuejing) |
| 9 | <img src="09-shuyan/icon-rounded.svg" width="72" height="72" alt="書簷"> | <img src="09-shuyan/icon-round.svg" width="40" height="40" alt="書簷（圓形）"> | **書簷** | 一本倒扣的書，就是遮雪的屋頂 | [`09-shuyan`](09-shuyan) |
| 10 | <img src="10-xueqiu/icon-rounded.svg" width="72" height="72" alt="雪球"> | <img src="10-xueqiu/icon-round.svg" width="40" height="40" alt="雪球（圓形）"> | **雪球** | 把一整個故事的世界，裝進手心的雪球 | [`10-xueqiu`](10-xueqiu) |
| 11 | <img src="11-liuchu/icon-rounded.svg" width="72" height="72" alt="六出"> | <img src="11-liuchu/icon-round.svg" width="40" height="40" alt="六出（圓形）"> | **六出** | 六間屋子圍成一片雪花 | [`11-liuchu`](11-liuchu) |
| 12 | <img src="12-zhisan/icon-rounded.svg" width="72" height="72" alt="紙傘"> | <img src="12-zhisan/icon-round.svg" width="40" height="40" alt="紙傘（圓形）"> | **紙傘** | 從天上看，一把油紙傘走在雪裡 | [`12-zhisan`](12-zhisan) |
| 13 | <img src="13-xuetu/icon-rounded.svg" width="72" height="72" alt="雪兔"> | <img src="13-xuetu/icon-round.svg" width="40" height="40" alt="雪兔（圓形）"> | **雪兔** | 用雪捏的小兔，豎起葉子耳朵在聽 | [`13-xuetu`](13-xuetu) |
| 14 | <img src="14-shengwu/icon-rounded.svg" width="72" height="72" alt="聲屋"> | <img src="14-shengwu/icon-round.svg" width="40" height="40" alt="聲屋（圓形）"> | **聲屋** | 聲波起伏成一間屋子，頂上積著雪 | [`14-shengwu`](14-shengwu) |
| 15 | <img src="15-yin/icon-rounded.svg" width="72" height="72" alt="聽雪居印"> | <img src="15-yin/icon-round.svg" width="40" height="40" alt="聽雪居印（圓形）"> | **聽雪居印** | 把 App 名字刻成一方朱印 | [`15-yin`](15-yin) |

第 15 款的字縮小後會糊，比較適合用在啟動畫面或介紹圖。

## 換成 App 的圖示

把選定那一款的 `android/drawable/` 裡三個檔案，複製到 `app/src/main/res/drawable/`，覆蓋原本的 `ic_launcher.xml`。`AndroidManifest.xml` 不用改。

以第 3 款為例，在專案根目錄執行：

```bash
cp docs/app-icons/03-baihu/android/drawable/*.xml app/src/main/res/drawable/
```

想讓 README 開頭的圖示一起換，再執行：

```bash
cp docs/app-icons/03-baihu/icon-rounded.svg docs/app-icon.svg
```

## 每個資料夾的內容

| 檔案 | 用途 |
|---|---|
| `icon.svg` | 滿版方形原圖 |
| `icon-rounded.svg` | 圓角方形，角落透明 |
| `icon-round.svg` | 圓形，外圍透明 |
| `png/icon-*.png` | 滿版方形，沒有透明；上架商店用 512 |
| `png/icon-rounded-*.png` | 圓角方形，透明背景 |
| `png/icon-round-*.png` | 圓形，透明背景 |
| `android/drawable/` | Android 自適應圖示（前景、背景分層的向量檔），手機會自己裁形狀 |

PNG 都有 1024、512、192、144、96、72、48 這幾種尺寸。

第 2、15 款的字形取自 Noto Sans TC 與 Noto Serif TC（SIL Open Font License 1.1），已轉成外框，不需要安裝字型。
