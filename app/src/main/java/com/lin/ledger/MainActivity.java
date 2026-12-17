package com.lin.ledger;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.core.app.NotificationCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public final class MainActivity extends Activity {
    private static final int PICK_XLSX = 51;
    private static final int PICK_IMAGE = 52;
    private static final String RECEIPT_PREFIX = "https://appassets.androidplatform.net/receipt/";

    private WebView webView;
    private Database database;
    private Receipts receipts;
    private volatile JSONArray stagedRows;
    private volatile Uri stagedImportUri;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        database = new Database(this);
        receipts = new Receipts(this);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(248, 248, 244));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(248, 248, 244));
        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        webView = new WebView(this);
        setContentView(webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(false);
        webView.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                return receiptResponse(url);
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
        webView.loadUrl("file:///android_asset/index.html");
        createNotificationChannel();
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 61);
        }
    }

    private void send(String method, String value) {
        String safe = JSONObject.quote(value == null ? "" : value);
        runOnUiThread(() -> webView.evaluateJavascript(
                "window.nativeResult && window.nativeResult(" + JSONObject.quote(method) + "," + safe + ")", null));
    }

    private void sendSnapshot() {
        send("snapshot", database.snapshot(""));
    }

    private void releaseStagedImport() {
        if (stagedImportUri == null) return;
        try {
            getContentResolver().releasePersistableUriPermission(stagedImportUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
            // The picker may have granted a temporary URI without a persistent permission.
        }
        stagedImportUri = null;
    }

    private void pruneReceipts() {
        receipts.prune(new HashSet<>());
    }

    private final class Bridge {
        @JavascriptInterface public void ready() { sendSnapshot(); }
        @JavascriptInterface public void refresh() { sendSnapshot(); }

        @JavascriptInterface public void saveTransaction(String raw) {
            try {
                long id = database.saveTransaction(new JSONObject(raw));
                send("saved", String.valueOf(id));
                sendSnapshot();
            } catch (Exception error) {
                send("error", error.getMessage());
            }
        }

        @JavascriptInterface public void editTransaction(long id) { send("editTransaction", database.getTransaction(id)); }

        @JavascriptInterface public void deleteTransaction(long id) {
            database.deleteTransactions(new JSONArray().put(id));
            sendSnapshot();
        }

        @JavascriptInterface public void restoreTransaction(String raw) {
            try {
                database.restoreTransaction(new JSONObject(raw));
                sendSnapshot();
            } catch (Exception error) {
                send("error", "撤销失败");
            }
        }

        @JavascriptInterface public void deleteTransactions(String ids) {
            try {
                database.deleteTransactions(new JSONArray(ids));
                sendSnapshot();
            } catch (JSONException error) {
                send("error", error.getMessage());
            }
        }

        @JavascriptInterface public void importFile() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                startActivityForResult(intent, PICK_XLSX);
            });
        }

        @JavascriptInterface public void confirmImport() {
            if (stagedRows == null) {
                send("error", "没有待导入的账单");
                return;
            }
            JSONObject result = database.importRows(stagedRows);
            stagedRows = null;
            releaseStagedImport();
            send("imported", result.toString());
            sendSnapshot();
        }

        @JavascriptInterface public void cancelImport() {
            stagedRows = null;
            releaseStagedImport();
        }

        @JavascriptInterface public void addAccount(String name, String balance, String openingDate) {
            try {
                if (name.trim().isEmpty()) throw new IllegalArgumentException();
                String normalized = balance == null ? "" : balance.trim();
                Long cents = normalized.isEmpty() ? null : Math.round(Double.parseDouble(normalized) * 100);
                database.addAccount(name.trim(), cents, openingDate);
                database.setPreference("lastAccount", name.trim());
                sendSnapshot();
            } catch (Exception error) {
                send("error", "账户金额无效或名称为空");
            }
        }

        @JavascriptInterface public void saveBudget(String month, String amount) {
            try {
                database.saveBudget(month, Math.round(Double.parseDouble(amount) * 100));
                sendSnapshot();
            } catch (Exception error) { send("error", "预算金额无效"); }
        }

        @JavascriptInterface public void saveCategoryBudget(String category, String amount) {
            try {
                database.saveCategoryBudget(category, Math.round(Double.parseDouble(amount) * 100));
                sendSnapshot();
            } catch (Exception error) { send("error", "预算金额无效"); }
        }

        @JavascriptInterface public void addCategory(String name, String parent) {
            database.addCategory(name, parent);
            sendSnapshot();
        }

        @JavascriptInterface public void adjust(long id, String field, String value) {
            database.adjustTransaction(id, field, value);
            sendSnapshot();
        }

        @JavascriptInterface public void assignAccounts(String ids, String account) {
            try {
                database.assignAccounts(new JSONArray(ids), account);
                sendSnapshot();
            } catch (JSONException error) { send("error", error.getMessage()); }
        }

        @JavascriptInterface public void report(String from, String to, String category) {
            send("report", database.totals(from, to, category).toString());
        }

        @JavascriptInterface public void categorySummary(String month) {
            send("categorySummary", database.categorySummary(month).toString());
        }

        @JavascriptInterface public void learnRule(String merchant, String product, String category) {
            database.learnRule(merchant, product, category);
            sendSnapshot();
        }

        @JavascriptInterface public void setPref(String key, String value) { database.setPreference(key, value); }

        @JavascriptInterface public void clearTransactions() {
            database.clearTransactions();
            sendSnapshot();
        }

        @JavascriptInterface public void resetAll() {
            database.resetAll();
            pruneReceipts();
            sendSnapshot();
        }

        @JavascriptInterface public void editImportError(long id) { send("errorDetails", database.getImportError(id)); }

        @JavascriptInterface public void fixError(long id, String raw) {
            try {
                database.fixImportError(id, new JSONObject(raw));
                sendSnapshot();
            } catch (Exception error) { send("error", "修正内容无效"); }
        }

        @JavascriptInterface public void removeError(long id) {
            database.deleteImportError(id);
            sendSnapshot();
        }

        @JavascriptInterface public void keepReceipts(String json) {
            try {
                JSONArray values = new JSONArray(json);
                Set<String> tokens = new HashSet<>();
                for (int index = 0; index < values.length(); index++) tokens.add(values.optString(index));
                receipts.prune(tokens);
            } catch (JSONException ignored) { }
        }

        @JavascriptInterface public void chooseImage() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(intent, PICK_IMAGE);
            });
        }

        @JavascriptInterface public void notifyBudget(String title, String body) { showNotification(title, body); }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == PICK_XLSX) {
            stagedRows = null;
            releaseStagedImport();
            stagedImportUri = uri;
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) {
                stagedImportUri = null;
            }
            new Thread(() -> {
                try {
                    JSONArray rows;
                    try (java.io.InputStream input = getContentResolver().openInputStream(uri)) {
                        rows = WeChatBill.parse(input);
                    }
                    stagedRows = rows;
                    JSONObject summary = database.previewRows(rows);
                    send("preview", summary.toString());
                } catch (Exception error) {
                    releaseStagedImport();
                    send("error", "无法读取账单，请确认是微信导出的 .xlsx 文件。");
                }
            }, "wechat-bill-import").start();
        } else if (requestCode == PICK_IMAGE) {
            new Thread(() -> {
                try {
                    String token = receipts.importImage(uri);
                    runOnUiThread(() -> send("image", token));
                } catch (IOException error) {
                    runOnUiThread(() -> send("error", "无法读取这张小票图片。"));
                }
            }, "receipt-import").start();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel("budget", "预算提醒", NotificationManager.IMPORTANCE_DEFAULT));
        }
    }

    private void showNotification(String title, String body) {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "budget")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        manager.notify(title.hashCode() ^ body.hashCode(), builder.build());
    }

    @Override
    protected void onDestroy() {
        if (webView != null) webView.destroy();
        if (database != null) database.close();
        super.onDestroy();
    }
}
