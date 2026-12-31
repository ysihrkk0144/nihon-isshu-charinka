# Android版 日本一周チャリンカー

横画面のAndroidアプリです。リポジトリ直下のゲームをAPKに同梱し、AndroidのWebViewで表示します。Android 8.0以上が対象です。端末のAndroid System WebViewは利用できる最新版に更新してください。ブラウザ版のセーブ、ランキング、スタンプはAndroidアプリ版とは別に保存されます。

## Android端末で試す

APKを端末に保存し、ファイルアプリから開いてインストールします。端末に確認が表示された場合は、使ったファイルアプリについてインストールを許可します。ホーム画面に「日本一周チャリンカー」のアイコンが出ます。機内モードでの起動、左右の横画面、タップでのジャンプ、ゲーム音、「続きから」での再開を確認できます。

## GitHub Actionsで次の版を作る

1. リポジトリのルートに `.github/workflows/build-apk.yml` と `android/` を置きます。ゲーム本体の `index.html` はルートに置きます。
2. GitHubの **Settings → Secrets and variables → Actions → New repository secret** で、名前 `ANDROID_DEBUG_KEYSTORE_B64` に、このアプリ専用の鍵をBase64にしたテキストを登録します。鍵ファイルとテキストはリポジトリや配布用ZIPに入れず、安全な場所に保管します。
3. **Actions → Build APK → Run workflow** で対象ブランチを選びます。成功した実行の **Artifacts → charinka-android-apk** をダウンロードし、ZIP内のAPKを開きます。

上書き更新には同じアプリID `io.github.ysihrkk0144.charinka` と同じ署名鍵を使います。新しいAPKを作るときは `app/build.gradle` の `versionCode` を増やし、`versionName` をゲームの版に合わせます。初回の値は `104` と `1.0.4` です。

## ローカルビルド

JDK 17、Gradle 8.9、Android SDK Platform 35、Build Tools 35.0.0 を使います。Android SDKの場所を `ANDROID_HOME` に、専用のJKSファイルの絶対パスを `CHARINKA_ANDROID_KEYSTORE` に設定します。リポジトリのルートから次を実行します。

```bash
gradle -p android :app:assembleDebug
```

出力は `android/app/build/outputs/apk/debug/app-debug.apk` です。この構成のデバッグ鍵は端末テスト用です。
