# Xに渡す（x-share-relay）

YouTubeの共有を受け取り、X（Twitter）の投稿画面へ「動画タイトル URL」の形で渡し直すAndroidアプリです。画面はなく、共有先として選ぶだけで動きます。

**例：音乃瀬奏「アイシカケ」のMVを共有したとき**

<img src="docs/demo.gif" width="480" alt="例：YouTubeの共有から「Xに渡す」を選ぶと、Xの投稿画面に動画のタイトルとURLが入る">

Pixel 10での録画です。待ち時間を縮め、個人情報は隠しています。

## 作った理由

YouTubeの共有シートの最初の列から「X」を選ぶと、投稿画面が開かずタイムラインが表示されることがあります（2026-12-29、Pixel 10 / Android 17、X 12.54.3、YouTube 21.51.370で確認）。また、投稿画面が開いた場合も、動画タイトルは入りません。

## インストール

1. スマホで[Releases](https://github.com/f2sk/x-share-relay/releases/latest)を開き、APKをダウンロードする
2. ブラウザからのインストール（提供元不明のアプリ）を許可して、APKを開く

起動画面がないので、アプリ一覧（ドロワー）には出ません。

## 使い方

1. YouTubeの「共有」→ 列の右端の「その他」
2. Android標準の共有画面で「Xに渡す」を選ぶ（初回は下のほうにあることがあります。一度使うと、最初のほうに出やすくなります）

タイトルが付くのは、YouTubeアプリから共有したときです。Chromeで開いたYouTubeから共有すると、タイトルが渡されず、URLだけになります。

## アンインストール

ドロワーにアイコンがないため、Androidの設定から削除します。

1. 「設定」→「アプリ」を開き、アプリの一覧から「Xに渡す」を選ぶ
2. 「アンインストール」を押す

PCにつないでいる場合は、次のコマンドでも削除できます。

```
adb uninstall com.f2sk.xrelay
```

仕事用プロファイルがある端末では、「仕事用」側にも残っていないか確認してください。片方に署名の違う版が残っていると、新しいAPKを入れられません。上のadbコマンドは両方から削除します。

アプリは設定やデータを保存しないので、削除で失われるものはありません。

## 渡す文字列

| 受け取るURL | Xに渡すURL |
|---|---|
| `youtube.com/watch?v=ID&si=...` | `https://youtu.be/ID` |
| `youtu.be/ID?si=...&t=7` | `https://youtu.be/ID?t=7` |
| `youtube.com/live/ID?si=...` | `https://youtu.be/ID` |
| `youtube.com/shorts/ID?si=...` | `https://youtube.com/shorts/ID` |

共有元の追跡用パラメータ `si` を外し、開始位置 `t` などは残します。アプリ自体は通信せず、権限も使いません。

## ビルド

JDK 17以上とAndroid SDKが必要です（Android 8.0以降で動作する設定）。

```
./gradlew assembleDebug
adb install -r --user 0 app/build/outputs/apk/debug/app-debug.apk
```

`--user 0` を付けないと、仕事用プロファイル（Islandなど）にも入ります。

自分でビルドしたものは署名が違うため、Releases版に上書きできません。入れ替えるときは先にアンインストールしてください。

X、YouTubeの公式とは関係のない個人制作のアプリです。
