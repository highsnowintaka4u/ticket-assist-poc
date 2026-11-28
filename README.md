# Ticket Assist PoC

Android Autofill Framework の技術検証用アプリ(模擬フォームのみ対象。実在サイトへの接続・操作は行わない)。
架空のテストデータのみ登録すること。`INTERNET` 権限なし。データは Android Keystore(AES-256-GCM)で暗号化して端末内に保存。

## ビルド
```bash
export ANDROID_HOME=/opt/android-sdk   # 環境に合わせる
gradle testDebugUnitTest assembleDebug # APK: app/build/outputs/apk/debug/app-debug.apk
```
版数は暫定 [仮]: AGP 8.13.2 / Kotlin 2.2.10 / Gradle 8.14.3 / compileSdk 36 / minSdk 31。

## 実機での使い方(Galaxy S26 Ultra)
1. APK をインストールして起動。
2. 「入力情報を登録・編集」で架空データを入力して保存。
3. 「自動入力サービスを設定する」→ 本アプリを選択(Samsung の設定画面の名称は **[要実機確認]**)。
4. 「自動入力検証用フォームを開く」→ 各欄をタップ → 候補「登録情報で自動入力」を選択。
5. 「入力完了確認」「自動入力状態確認」で結果を確認。

## 検証状況(正直な記録)
| 項目 | 状態 |
|---|---|
| ユニットテスト(暗号化・保存・判定・パッケージ制限・分割値) 18 件 | 成功(CI 可) |
| APK ビルド、`INTERNET` 権限なし | 確認済み |
| 起動、登録、再起動後の保持、初期化(画面操作) | OK(利用者の実機報告。詳細未記録) |
| Autofill 候補の表示、6 項目の入力、`jp.furigana` の認識、分割フォーム | OK(利用者の実機報告。表示方法・項目別は未記録) |
| 対象外アプリへ情報を出さないこと(実機) | Chrome で候補が出ないことを利用者が確認。ただし Chrome の自動入力サービス設定は未確認で、他アプリでも **未検証**(コード上は PackagePolicy で拒否、単体テスト済み) |
| Android Keystore の実動作 | **未検証**(JVM テストは通常の AES 鍵で代替。`androidTest` は書いたがコンパイルのみ、実行は端末で `gradle connectedDebugAndroidTest`) |

## 構成
`FieldClassifier`(ヒント優先の判定)/ `PackagePolicy`(自アプリ限定)/ `PocAutofillService` / `CryptoBox` / `ProfileRepository`。
