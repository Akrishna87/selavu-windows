# Selavu (செலவு) for Windows

The Windows version of [Selavu](https://github.com/Akrishna87/selavu), the expense manager: same
features, same ledger format, same Excel/CSV export and import. Everything stays on the PC: no account,
no bank linking, and no network access.

## Features

- **Home**: Day / Week / Month / Year with ‹ › stepping, balance, period income/spending/net, entries
  grouped by day, big Expense and Income buttons
- **Entries**: amount, category, date, note; **repeating** entries (daily to yearly) logged when due
- **Accounts and currencies**: banks, cards, cash, wallets, per-currency groups (never mixed), transfers
  (including between currencies)
- **Credit cards**: limit, statement and due days, bill tracking, *Pay bill*, and **bill reminders** as
  Windows notifications (checked while the app is open)
- **Budget** per currency, weekly or monthly, with the daily allowance for the rest of the period
- **Reports**: donut by category, bars by day or month, tap a category for its entries
- **Settings**: categories, repeating entries, main currency (Indian digit grouping), week start
- **Export / Import**: one `.xlsx` workbook, or three CSV files into a folder; import reads both,
  several at once, skipping entries already there

Windows extras: left navigation, content kept to a readable width, `Esc` goes back, `Ctrl+E` / `Ctrl+I`
add an expense / income.

Data lives in `%APPDATA%\Selavu\ledger.json` (the previous copy is kept as `ledger.backup.json`), the same
JSON format as the Android app. To move data between them, use Export on one and Import on the other.

## How it's built

Kotlin and Compose Multiplatform (desktop) with Material 3. The money, period, budget, repeat, CSV and
Excel logic in `core/` and the screens in `ui/` are shared with the Android app's code; what differs is
the window and navigation (`Main.kt`, `ui/App.kt`), file dialogs (`FilePicker.kt`), storage location
(`data/Store.kt`) and notifications (`data/BillReminders.kt`).

## Building

Needs JDK 17+.

```
./gradlew test        # unit tests
./gradlew run         # run the app
./gradlew packageReleaseMsi   # Windows only: build/compose/binaries/main-release/msi/
```

The [workflow](.github/workflows/windows.yml) runs the tests, builds the MSI on a Windows runner and
publishes it as the `selavu-windows-latest` release.

## Code signing

Unsigned installers make Windows SmartScreen show a warning. To sign the MSI in CI, add two repository
secrets (Settings → Secrets and variables → Actions): `WINDOWS_CERT_PFX_BASE64` (your code-signing
certificate as a `.pfx`, base64-encoded: `base64 -w0 cert.pfx`) and `WINDOWS_CERT_PASSWORD`. The workflow
then signs and verifies `Selavu-Setup.msi` with a SHA-256 timestamp; without them it skips the step.

### Self-signed builds

Without a purchased certificate, CI signs each installer with a self-signed certificate and publishes its
public half as `Selavu-Signing.cer` next to the MSI. Signing makes tampering detectable, but Windows only
trusts the publisher on PCs where that certificate is installed (double-click the `.cer`, *Install
Certificate*, *Local Machine*, place it in *Trusted Root Certification Authorities* **and** *Trusted
Publishers*). Everyone else still sees the SmartScreen warning (*More info*, then *Run anyway*). Because a
new certificate is made for each build, only install one you trust from this repository's release. For one
stable identity across builds, add the two secrets above.

## Security checks

`security.yml` runs CodeQL on the Kotlin code, submits the dependency tree to GitHub's dependency graph
(Dependabot then alerts on vulnerable dependencies), and checks the dependencies against the OSV
database on every push to `main`, every pull request and weekly. Dependabot also opens update PRs.
