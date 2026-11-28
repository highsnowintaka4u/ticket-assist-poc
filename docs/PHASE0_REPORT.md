# Phase 0 報告(事前調査)

調査日: 2026-11-22(読み取り専用で実施)。数値・版は **[仮]**/**[未確認]** を付す。

## 環境(実測)
| 項目 | 結果 |
|---|---|
| OS | Linux(クラウドコンテナ。実機・エミュレータ・KVM なし) |
| JDK | OpenJDK 21.0.13 |
| Gradle | 8.14.3 |
| Android SDK | 調査時点では未導入(後に承認を得て導入: platform-36、build-tools 36.0.0 / 35.0.0、platform-tools) |
| 既存プロジェクト | なし |

## 技術構成(案)
Kotlin + 標準 View(依存なし)/ AGP 8.13.2・Kotlin 2.2.10 **[仮]**(AGP 8.13.2 が Google Maven にあることのみ確認、リリースノートは **[未確認]**)/ minSdk 31・compileSdk/targetSdk 36 **[仮]**。

## Autofill Framework の要件(一次情報での確認は **[未確認]**)
- `AutofillService` 継承、`BIND_AUTOFILL_SERVICE` 権限、`android.service.autofill.AutofillService` の intent-filter、`android.autofill` メタデータ。
- 入力欄の判定は `AssistStructure` の `ViewNode.getAutofillHints()` を優先。フリガナは独自ヒント。
- 自アプリ限定は要求元パッケージの検査で行う。

## リスク
| # | リスク | 対策 |
|---|---|---|
| R1 | Samsung の自動入力設定・キーボードが候補表示を妨げる | 実機で表示方法を記録 |
| R2 | 独自ヒントが `AssistStructure` に出ない | ID でのフォールバック判定 |
| R3 | AGP と Gradle の版不整合 | 8.13.x + 8.14.3 で解決済み(ビルド確認済み) |
| R4 | Maven Central の 429 | 再試行で解消(1 回発生) |
| R5 | 個人情報の混入 | 架空データのみ、ログに値を出さない |
| R6 | 実機がない環境 | 実機検証は利用者の端末で行う |
| R7 | 対象外アプリへの提供 | PackagePolicy と単体テスト、実機での確認 |

## 実装計画
Phase 1(基本アプリ)→ Phase 2(AutofillService)→ Phase 3(実機検証)→ Phase 4(報告)。進捗は `docs/POC_RESULT.md` を参照。
