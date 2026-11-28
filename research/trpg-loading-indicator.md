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

- Prompter の BOM を `2026.11.01` に更新し、`IndeterminateLoading()` を追加して
  不定進行のローディングをすべて差し替えた（進捗率があるダウンロード表示は据え置き）。

## 未検証

- ローカル environment には Android SDK がないため、コンパイルと実機表示は GitHub Actions と
  ADB での確認が必要。
