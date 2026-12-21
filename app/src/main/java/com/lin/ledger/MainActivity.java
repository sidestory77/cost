package com.lin.ledger;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final int PICK_XLSX = 51;
    private static final int PICK_IMAGE = 52;
    private static final int PICK_BACKGROUND = 53;
    private static final int EXPORT_CSV = 54;
    private static final int EXPORT_JSON = 55;
    private static final int EXPORT_XLSX = 56;
    private static final int PICK_SCREENSHOT = 57;
    private static final int RECORD_AUDIO_FOR_VOICE = 58;
    private static final int POST_BUDGET_NOTIFICATIONS = 61;
    private static final String RECEIPT_PREFIX = "https://appassets.androidplatform.net/receipt/";
    private static final String APP_URL = "file:///android_asset/index.html";

    private WebView webView;
    private Database database;
    private Receipts receipts;
    private volatile boolean pageReady;

    // Keep database reads, writes and file cleanup in the same order as the WebView calls.
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> new Thread(r, "ledger-worker"));
    private JSONArray stagedRows;
    private String pendingReceipt;
    private String pendingBackground;
    private volatile byte[] pendingExportContent;
    private volatile String pendingExportName;
    private volatile String pendingExportMime;
    private volatile String pendingExportKind;
    private SpeechRecognizer speechRecognizer;
    private boolean voicePermissionPending;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        database = new Database(this);
        receipts = new Receipts(this);
        createNotificationChannel();
        webView = new WebView(this);
        FrameLayout container = new FrameLayout(this);
        container.addView(webView);
        setContentView(container);
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), container);
        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (Build.VERSION.SDK_INT >= 35) {
            // Android 15 lays the window out under the status bar and navigation controls.
            ViewCompat.setOnApplyWindowInsetsListener(container, (view, insets) -> {
                Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return WindowInsetsCompat.CONSUMED;
            });
        }
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);
        webView.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !APP_URL.equals(request.getUrl().toString());
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return receiptResponse(request.getUrl().toString());
            }

            private WebResourceResponse receiptResponse(String url) {
                if (!url.startsWith(RECEIPT_PREFIX)) return null;
                String token = url.substring(RECEIPT_PREFIX.length());
                if (token.contains("?") || token.contains("#") || token.contains("/") || token.contains("%")) {
                    return receipts.open("");
                }
                return receipts.open(token);
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new Bridge(), "Ledger");
        webView.loadUrl(APP_URL);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, POST_BUDGET_NOTIFICATIONS);
        }
    }

    @SuppressWarnings("deprecation")
    private void applySystemBars(boolean night) {
        runOnUiThread(() -> {
            if (webView == null || isFinishing()) return;
            WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), webView);
            bars.setAppearanceLightStatusBars(!night);
            bars.setAppearanceLightNavigationBars(!night);
            int background = night ? Color.rgb(16, 20, 27) : Color.rgb(248, 248, 244);
            getWindow().getDecorView().setBackgroundColor(background);
            if (webView.getParent() instanceof ViewGroup) ((ViewGroup) webView.getParent()).setBackgroundColor(background);
            getWindow().setStatusBarColor(background);
            getWindow().setNavigationBarColor(background);
            webView.setBackgroundColor(background);
            if (Build.VERSION.SDK_INT >= 35) {
                getWindow().setNavigationBarContrastEnforced(false);
                getWindow().setStatusBarContrastEnforced(false);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pageReady) runTask(this::sendSnapshot);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == POST_BUDGET_NOTIFICATIONS && pageReady && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            runTask(this::sendSnapshot);
        } else if (requestCode == RECORD_AUDIO_FOR_VOICE) {
            boolean requestStillOpen = voicePermissionPending;
            voicePermissionPending = false;
            if (requestStillOpen && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startOnDeviceRecognition();
            } else if (requestStillOpen) {
                send("voiceError", "需要麦克风权限才能语音记账");
            }
        }
    }

    private void requestVoiceEntry() {
        if (Build.VERSION.SDK_INT < 31 || !SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            send("voiceError", "此设备没有可用的离线中文语音识别");
            return;
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            voicePermissionPending = true;
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_FOR_VOICE);
            return;
        }
        startOnDeviceRecognition();
    }

    @SuppressLint("MissingPermission")
    private void startOnDeviceRecognition() {
        if (Build.VERSION.SDK_INT < 31 || !SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            send("voiceError", "此设备没有可用的离线中文语音识别");
            return;
        }
        destroySpeechRecognizer();
        try {
            speechRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new VoiceListener());
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN");
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zh-CN");
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
            speechRecognizer.startListening(intent);
            send("voiceListening", "");
        } catch (RuntimeException unavailable) {
            destroySpeechRecognizer();
            send("voiceError", "无法启动离线语音识别");
        }
    }

    private void destroySpeechRecognizer() {
        SpeechRecognizer current = speechRecognizer;
        speechRecognizer = null;
        if (current != null) current.destroy();
    }

    private void cancelVoiceRecognition() {
        voicePermissionPending = false;
        destroySpeechRecognizer();
    }

    private String firstSpeechResult(Bundle results) {
        if (results == null) return "";
        java.util.ArrayList<String> values = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        return values == null || values.isEmpty() || values.get(0) == null ? "" : values.get(0);
    }

    private void sendVoiceDraft(String text) {
        VoiceEntryParser.Draft draft = VoiceEntryParser.parse(text,
                java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Shanghai")));
        try {
            JSONObject result = new JSONObject();
            result.put("source", "voice");
            result.put("transcript", draft.transcript);
            result.put("amount", draft.amount);
            result.put("date", draft.date);
            result.put("kind", draft.kind);
            result.put("merchant", draft.merchant);
            result.put("product", draft.product);
            result.put("category", draft.category);
            result.put("recognized", !text.trim().isEmpty());
            send("voiceParsed", result.toString());
        } catch (JSONException impossible) {
            send("voiceError", "无法整理语音记账内容");
        }
    }

    private final class VoiceListener implements RecognitionListener {
        @Override public void onReadyForSpeech(Bundle params) { send("voiceReady", ""); }
        @Override public void onBeginningOfSpeech() { send("voiceCapturing", ""); }
        @Override public void onRmsChanged(float rmsDb) { }
        @Override public void onBufferReceived(byte[] buffer) { }
        @Override public void onEndOfSpeech() { send("voiceProcessing", ""); }

        @Override public void onError(int error) {
            destroySpeechRecognizer();
            String message;
            if (error == SpeechRecognizer.ERROR_NO_MATCH) message = "没有听清，请再说一次";
            else if (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) message = "等待语音超时，请再说一次";
            else if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) message = "需要麦克风权限才能语音记账";
            else if (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED || error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)
                message = "此设备尚未安装离线中文语音";
            else message = "语音识别没有完成，请再试一次";
            send("voiceError", message);
        }

        @Override public void onResults(Bundle results) {
            String text = firstSpeechResult(results);
            destroySpeechRecognizer();
            if (text.trim().isEmpty()) send("voiceError", "没有听清，请再说一次");
            else sendVoiceDraft(text);
        }

        @Override public void onPartialResults(Bundle partialResults) {
            String text = firstSpeechResult(partialResults);
            if (!text.trim().isEmpty()) send("voicePartial", text);
        }

        @Override public void onEvent(int eventType, Bundle params) { }
    }

    @Override
    public void onBackPressed() {
        if (!pageReady || webView == null) {
            super.onBackPressed();
            return;
        }
        webView.evaluateJavascript("window.handleBack && window.handleBack()", handled -> {
            if (webView != null && !"true".equals(handled)) super.onBackPressed();
        });
    }

    private void send(String method, String value) {
        String safe = JSONObject.quote(value == null ? "" : value);
        runOnUiThread(() -> {
            if (webView != null && !isFinishing()) {
                webView.evaluateJavascript("window.nativeResult && window.nativeResult("
                        + JSONObject.quote(method) + "," + safe + ")", null);
            }
        });
    }

    private void sendSnapshot() {
        send("snapshot", database.snapshot(""));
    }

    private interface Task {
        void run() throws Exception;
    }

    private void runTask(Task task) {
        runTask(task, "操作失败，请重试");
    }

    private synchronized void runTask(Task task, String failure) {
        if (worker.isShutdown()) return;
        worker.execute(() -> {
            try {
                task.run();
            } catch (Exception error) {
                send("error", failure);
            }
        });
    }

    private void openPicker(int request, String mime) {
        runOnUiThread(() -> {
            if (webView == null || isFinishing()) return;
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(mime);
            try {
                startActivityForResult(intent, request);
            } catch (ActivityNotFoundException error) {
                send("error", "无法打开系统文件选择器");
            }
        });
    }

    private void openGalleryPicker(int request) {
        runOnUiThread(() -> {
            if (webView == null || isFinishing()) return;
            try {
                Intent photos = Build.VERSION.SDK_INT >= 33
                        ? new Intent(MediaStore.ACTION_PICK_IMAGES)
                        : new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                photos.setType("image/*");
                if (photos.resolveActivity(getPackageManager()) == null) {
                    Intent files = new Intent(Intent.ACTION_GET_CONTENT);
                    files.setType("image/*");
                    files.addCategory(Intent.CATEGORY_OPENABLE);
                    files.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
                    startActivityForResult(files, request);
                } else {
                    startActivityForResult(photos, request);
                }
            } catch (ActivityNotFoundException error) {
                send("error", "无法打开相册");
            }
        });
    }

    private void openBackgroundPicker() {
        openGalleryPicker(PICK_BACKGROUND);
    }

    private void clearData(boolean reset) {
        if (reset) database.resetAll();
        else database.clearTransactions();
        stagedRows = null;
        pendingReceipt = null;
        pendingBackground = null;
        receipts.prune(database.receiptTokens());
        sendSnapshot();
    }

    private void prepareExport(String kind) {
        boolean csv = "csv".equals(kind);
        boolean xlsx = "xlsx".equals(kind);
        pendingExportContent = xlsx
                ? database.exportXlsx()
                : (csv ? database.exportCsv() : database.exportJson()).getBytes(StandardCharsets.UTF_8);
        pendingExportKind = kind;
        pendingExportMime = xlsx ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                : csv ? "text/csv" : "application/json";
        pendingExportName = (xlsx ? "拾账-交易账单-" : csv ? "拾账-交易明细-" : "拾账-数据备份-")
                + java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai")) + (xlsx ? ".xlsx" : csv ? ".csv" : ".json");
        runOnUiThread(() -> {
            if (webView == null || isFinishing()) return;
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(pendingExportMime);
            intent.putExtra(Intent.EXTRA_TITLE, pendingExportName);
            try {
                startActivityForResult(intent, xlsx ? EXPORT_XLSX : csv ? EXPORT_CSV : EXPORT_JSON);
            } catch (ActivityNotFoundException error) {
                clearPendingExport();
                send("error", "无法打开系统保存位置");
            }
        });
    }

    private void clearPendingExport() {
        pendingExportContent = null;
        pendingExportName = null;
        pendingExportMime = null;
        pendingExportKind = null;
    }

    private void finishExport(Uri uri) {
        runTask(() -> {
            byte[] content = pendingExportContent;
            String kind = pendingExportKind;
            if (content == null) {
                send("error", "导出内容已失效，请重新导出");
                return;
            }
            try (OutputStream output = getContentResolver().openOutputStream(uri, "w")) {
                if (output == null) throw new java.io.IOException("No output stream");
                output.write(content);
                output.flush();
            }
            clearPendingExport();
            send("exported", kind);
        }, "无法写入导出文件");
    }

    private static long cents(String amount) {
        return new BigDecimal(amount.trim()).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private final class Bridge {
        @JavascriptInterface public void ready() {
            pageReady = true;
            refresh();
        }

        @JavascriptInterface public void refresh() { runTask(MainActivity.this::sendSnapshot); }

        @JavascriptInterface public void saveTransaction(String raw) {
            runTask(() -> {
                long id;
                try {
                    id = database.saveTransaction(new JSONObject(raw));
                } catch (IllegalArgumentException invalid) {
                    send("error", invalid.getMessage());
                    return;
                }
                send("saved", String.valueOf(id));
                sendSnapshot();
            }, "无法保存这笔交易");
        }

        @JavascriptInterface public void editTransaction(long id) {
            runTask(() -> send("editTransaction", database.getTransaction(id)));
        }

        @JavascriptInterface public void deleteTransaction(long id) {
            runTask(() -> {
                database.deleteTransaction(id);
                send("deleteTransaction", "");
                sendSnapshot();
            }, "删除失败");
        }

        @JavascriptInterface public void deleteInstallment(String plan) {
            runTask(() -> {
                database.deleteInstallment(plan);
                send("installmentDeleted", "");
                sendSnapshot();
            }, "删除失败");
        }

        @JavascriptInterface public void restoreTransaction(String raw) {
            runTask(() -> {
                database.restoreTransaction(new JSONObject(raw));
                send("restored", "");
                sendSnapshot();
            }, "撤销失败");
        }

        @JavascriptInterface public void deleteTransactions(String ids) {
            runTask(() -> {
                database.deleteTransactions(new JSONArray(ids));
                send("batchDeleted", "");
                sendSnapshot();
            }, "删除失败");
        }

        @JavascriptInterface public void importFile() {
            openPicker(PICK_XLSX, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        }

        @JavascriptInterface public void confirmImport() {
            runTask(() -> {
                if (stagedRows == null) {
                    send("error", "没有待导入的账单");
                    return;
                }
                JSONObject result = database.importRows(stagedRows);
                stagedRows = null;
                send("imported", result.toString());
                sendSnapshot();
            }, "导入失败，请重试");
        }

        @JavascriptInterface public void cancelImport() { runTask(() -> stagedRows = null); }

        @JavascriptInterface public void addAccount(String name, String balance) {
            runTask(() -> {
                Long amount = balance == null || balance.trim().isEmpty() ? null : cents(balance);
                database.addAccount(name.trim(), amount, null);
                database.setPreference("lastAccount", name.trim());
                sendSnapshot();
            }, "请检查账户名称和余额金额");
        }

        @JavascriptInterface public void saveBudget(String month, String amount) {
            runTask(() -> {
                database.saveBudget(month, cents(amount));
                sendSnapshot();
            }, "预算金额无效");
        }

        @JavascriptInterface public void saveCategoryBudget(String category, String amount) {
            // The form submits all rows, followed by a single refresh.
            runTask(() -> database.saveCategoryBudget(category, cents(amount)), "预算金额无效");
        }

        @JavascriptInterface public void addCategory(String name, String group) {
            runTask(() -> {
                database.addCategory(name, group);
                sendSnapshot();
            }, "无法添加分类");
        }

        @JavascriptInterface public void adjust(long id, String field, String value) {
            runTask(() -> {
                database.adjustTransaction(id, field, value);
                sendSnapshot();
            });
        }

        @JavascriptInterface public void assignAccounts(String ids, String account) {
            batchUpdate(ids, "account", account);
        }

        @JavascriptInterface public void batchUpdate(String ids, String field, String value) {
            runTask(() -> {
                database.batchUpdate(new JSONArray(ids), field, value);
                sendSnapshot();
            }, "无法批量修改交易");
        }

        @JavascriptInterface public void saveBatch(String raw) {
            runTask(() -> {
                try {
                    JSONObject edit = new JSONObject(raw);
                    database.batchUpdate(edit.getJSONArray("ids"), edit.getString("field"), edit.getString("value"), edit);
                } catch (IllegalArgumentException invalid) {
                    send("batchFailed", invalid.getMessage());
                    return;
                } catch (Exception failure) {
                    send("batchFailed", "无法批量修改交易");
                    return;
                }
                send("batchSaved", "");
                sendSnapshot();
            });
        }

        @JavascriptInterface public void exportCsv() {
            runTask(() -> prepareExport("csv"), "无法生成导出文件");
        }

        @JavascriptInterface public void exportJson() {
            runTask(() -> prepareExport("json"), "无法生成导出文件");
        }

        @JavascriptInterface public void exportXlsx() {
            runTask(() -> prepareExport("xlsx"), "无法生成导出文件");
        }

        @JavascriptInterface public void report(String from, String to, String category) {
            runTask(() -> send("report", database.totals(from, to, category).toString()), "无法读取报表");
        }

        @JavascriptInterface public void categorySummary(String month) {
            runTask(() -> send("categorySummary", database.categorySummary(month).toString()));
        }

        @JavascriptInterface public void learnRule(String merchant, String product, String category) {
            runTask(() -> {
                database.learnRule(merchant, product, category);
                sendSnapshot();
            });
        }

        @JavascriptInterface public void setPref(String key, String value) {
            runTask(() -> database.setPreference(key, value));
        }

        @JavascriptInterface public void setSystemBars(boolean night) {
            applySystemBars(night);
        }

        @JavascriptInterface public void clearTransactions() { runTask(() -> clearData(false)); }

        @JavascriptInterface public void resetAll() { runTask(() -> clearData(true)); }

        @JavascriptInterface public void editImportError(long id) {
            runTask(() -> send("errorDetails", database.getImportError(id)));
        }

        @JavascriptInterface public void fixError(long id, String raw) {
            runTask(() -> {
                database.fixImportError(id, new JSONObject(raw));
                sendSnapshot();
            }, "修正内容无效");
        }

        @JavascriptInterface public void removeError(long id) {
            runTask(() -> {
                database.deleteImportError(id);
                sendSnapshot();
            });
        }

        @JavascriptInterface public void keepReceipts(String json) {
            runTask(() -> {
                JSONArray values = new JSONArray(json);
                Set<String> tokens = new HashSet<>(database.receiptTokens());
                for (int index = 0; index < values.length(); index++) tokens.add(values.optString(index));
                // A snapshot can arrive before the image callback has updated the editor.
                if (pendingReceipt != null) {
                    if (tokens.contains(pendingReceipt)) pendingReceipt = null;
                    else tokens.add(pendingReceipt);
                }
                if (pendingBackground != null) tokens.add(pendingBackground);
                receipts.prune(tokens);
            });
        }

        @JavascriptInterface public void chooseImage() { openPicker(PICK_IMAGE, "image/*"); }

        @JavascriptInterface public void chooseBackgroundImage() { openBackgroundPicker(); }

        @JavascriptInterface public void pickScreenshot() { openGalleryPicker(PICK_SCREENSHOT); }

        @JavascriptInterface public void startVoiceEntry() {
            runOnUiThread(MainActivity.this::requestVoiceEntry);
        }

        @JavascriptInterface public void cancelVoiceEntry() {
            runOnUiThread(MainActivity.this::cancelVoiceRecognition);
        }

        @JavascriptInterface public void cancelBackgroundCrop() {
            runTask(() -> pendingBackground = null);
        }

        @JavascriptInterface public void saveBackgroundCrop(double left, double top, double width, double height) {
            runTask(() -> {
                String token = receipts.cropBackground(pendingBackground, left, top, width, height);
                database.setPreference("backgroundImage", token);
                pendingBackground = null;
                send("backgroundImage", token);
                sendSnapshot();
            }, "无法保存背景图片");
        }

        @JavascriptInterface public boolean notifyBudget(String title, String body) {
            return showNotification(title, body);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EXPORT_CSV || requestCode == EXPORT_JSON || requestCode == EXPORT_XLSX) {
            if (resultCode != RESULT_OK || data == null || data.getData() == null) {
                clearPendingExport();
                send("exportCancelled", "");
            } else {
                finishExport(data.getData());
            }
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == PICK_XLSX) {
            runTask(() -> {
                // Only parsed rows survive until confirmation. The picker's temporary grant suffices.
                stagedRows = null;
                JSONArray rows;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    rows = WeChatBill.parse(input);
                }
                JSONObject summary = database.previewRows(rows);
                stagedRows = rows;
                send("preview", summary.toString());
            }, "无法读取账单，请确认是微信导出的 .xlsx 文件。");
        } else if (requestCode == PICK_IMAGE) {
            runTask(() -> {
                pendingReceipt = receipts.importImage(uri);
                send("image", pendingReceipt);
            }, "无法读取这张小票图片。");
        } else if (requestCode == PICK_BACKGROUND) {
            runTask(() -> {
                pendingBackground = receipts.importImage(uri);
                send("backgroundSource", pendingBackground);
            }, "无法读取这张背景图片。");
        } else if (requestCode == PICK_SCREENSHOT) {
            runTask(() -> {
                send("screenshotProcessing", "");
                String token = receipts.importImage(uri);
                pendingReceipt = token;
                String recognized = "";
                Bitmap bitmap = receipts.readBitmap(token);
                try {
                    recognized = ScreenshotRecognizer.recognize(bitmap);
                } catch (Exception unavailable) {
                    recognized = "";
                } finally {
                    bitmap.recycle();
                }
                ScreenshotParser.Draft draft = ScreenshotParser.parse(recognized,
                        java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Shanghai")));
                JSONObject result = new JSONObject();
                result.put("source", "screenshot");
                result.put("receiptUri", token);
                result.put("amount", draft.amount);
                result.put("date", draft.date);
                result.put("kind", draft.kind);
                result.put("merchant", draft.merchant);
                result.put("product", draft.product);
                result.put("category", draft.category);
                result.put("accountHint", draft.accountHint);
                result.put("recognized", !recognized.trim().isEmpty());
                send("screenshotParsed", result.toString());
            }, "无法读取这张截图。");
        }
    }

    private void createNotificationChannel() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel("budget", "预算提醒", NotificationManager.IMPORTANCE_DEFAULT));
    }

    private boolean showNotification(String title, String body) {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false;
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null || !manager.areNotificationsEnabled()) return false;
        NotificationChannel channel = manager.getNotificationChannel("budget");
        if (channel == null || channel.getImportance() == NotificationManager.IMPORTANCE_NONE) return false;
        try {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "budget")
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true);
            manager.notify(title.hashCode() ^ body.hashCode(), builder.build());
            return true;
        } catch (SecurityException unavailable) {
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        pageReady = false;
        destroySpeechRecognizer();
        if (webView != null) {
            webView.removeJavascriptInterface("Ledger");
            if (webView.getParent() instanceof ViewGroup) ((ViewGroup) webView.getParent()).removeView(webView);
            webView.destroy();
            webView = null;
        }
        synchronized (this) {
            worker.execute(database::close);
            worker.shutdown();
        }
        super.onDestroy();
    }
}
