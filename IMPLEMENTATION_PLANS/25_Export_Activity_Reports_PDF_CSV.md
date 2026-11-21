# Export Activity Reports (PDF & CSV Download) Implementation Plan

This plan details how to generate and export formatted PDF reports and raw CSV spreadsheets of the child's screen time, top app usage, call/SMS logs, and safety alerts.

## Proposed Changes

### 1. FileProvider & Manifest Configuration
Configure `FileProvider` for secure PDF and CSV file sharing.
#### [MODIFY] `AndroidManifest.xml`
- Declare `<provider>` for `androidx.core.content.FileProvider`.
#### [NEW] `file_paths.xml`
- Define external files path for documents (`<external-files-path name="reports" path="Documents" />`).

### 2. Report Exporter Utility Component
Generate formatted PDF documents and CSV text files.
#### [NEW] `ActivityReportExporter.kt`
- Create `exportPdfReport(context: Context, rangeStats: FirestoreManager.RangeUsageStats, daysLabel: String, childEmail: String)` using native `android.graphics.pdf.PdfDocument`.
- Create `exportCsvReport(context: Context, rangeStats: FirestoreManager.RangeUsageStats, daysLabel: String)`.
- Triggers `Intent.ACTION_SEND` via `FileProvider.getUriForFile()`.

### 3. Parent Dashboard UI (Export Report Card)
Provide PDF and CSV export buttons on the dashboard.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add "📄 Export PDF" and "📊 Export CSV" buttons under the Historical Analytics card.
- Tapping presents the Android share sheet to open, email, or save the generated report file.