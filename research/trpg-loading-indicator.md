# trpg の読み込みアニメーションを Prompter に導入する

- 日付: 2026-11-28
- 依頼: trpg で使っている読み込み中アニメーションを Prompter の不定進行ローディングに採用する。

## 調査結果

- trpg の `ui/components/Common.kt` の `LoadingPane` と `ui/game/GameScreen.kt` は、
  `androidx.compose.material3.ContainedLoadingIndicator` を使っている。
  色は `containerColor = MaterialTheme.colorScheme.surfaceVariant`、
  `indicatorColor = MaterialTheme.colorScheme.primary`。
- この API は `ExperimentalMaterial3ExpressiveApi` で、`@OptIn` が必要。
- Prompter の Compose BOM は `2026.09.00` で、BOM POM 上の Material 3 は `1.4.0`。
  Google Maven の `material3-android-1.4.0.aar` の `classes.jar` には
  `ContainedLoadingIndicator` が存在せず、`LoadingIndicatorTokens` のみだった。
- trpg の BOM は `2026.11.01`（Material 3 `1.5.0`）で、
  `material3-android-1.5.0.aar` の `classes.jar` に `ContainedLoadingIndicator` を確認した。
- 出典: Google Maven の BOM POM / AAR
  （`https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/`）。

## 対応

- 初回試行で BOM を `2026.11.01` に更新したが、Compose 1.13.0 が入り
  compileSdk 37.1 を要求して CI の Kotlin ユニットテストが失敗した
  （build-apk run 46123378851）。
- BOM は `2026.09.00` に戻し、`androidx.compose.material3:material3:1.5.0` だけを明示指定した。
  Material 3 1.5.0 の AAR は `minCompileSdk=37`、`minCompileMinorSdk=0` で、現在の compileSdk 37.0 と互換。
- `IndeterminateLoading()` を追加し、不定進行のローディングをすべて差し替えた
  （進捗率があるダウンロード表示は据え置き）。

## 検証

- build-apk run 46123799017（commit `885f70b`）が成功。M1 17件、Kotlin 140件（失敗0）、
  debug APK ビルド、パッケージ/ABI/16KB 整合の検証を通過。

## 実機確認（ADB）

- 端末: `127.0.0.1:5555`（M08 / fuji）。`adb install -r` で debug APK を更新インストール。
  アプリデータの消去・アンインストール・DB削除は行っていない。
- 「情景」見出しの右に「AIでテーマを考える」ボタンが表示されることを確認。
- AI未設定時はボタンから設定画面へ案内されることを確認。
- 端末内AIモデル（2.59GB）をダウンロード・SHA-256検証済みの状態で、生成方法を CPU に保存して
  ボタンをタップ。ボタン内に trpg と同じ水色の morph アニメーションが表示され、
  「考える中…」→ 情景欄にテーマが反映されることを確認。
  - 1回目: `夢の残響`
  - 2回目（現在のテーマを考慮）: `光の粒子` — 同じ案を避けられた。
- 生成したテーマで「プロンプトを作成」を押すと英文プロンプトが表示され、一連の流れが成立した。
- 辞書更新確認中の設定画面でも同じ ContainedLoadingIndicator が表示されることを確認。
- 端末に置いた一時スクリーンショット/XMLは削除済み。テスト用に履歴1件が追加された可能性がある。
