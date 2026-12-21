package com.lin.ledger;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.net.Uri;
import android.webkit.WebResourceResponse;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/** Keeps a local, upright preview even after the picker's URI grant expires. */
final class Receipts {
    private static final Pattern TOKEN = Pattern.compile("[0-9a-f]{32}\\.jpg");
    private static final int SOURCE_LIMIT = 40 * 1024 * 1024;
    private static final int LONG_EDGE = 2048;
    private static final int MAX_PIXELS = 4 * 1024 * 1024;
    private final ContentResolver resolver;
    private final File directory;

    Receipts(Context context) {
        resolver = context.getContentResolver();
        directory = new File(context.getNoBackupFilesDir(), "receipts");
    }

    synchronized String importImage(Uri uri) throws IOException {
        if (uri == null || !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            throw new IOException("Expected a document URI");
        }
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS) && !directory.mkdirs()) {
            throw new IOException("Cannot create receipt directory");
        }
        String token = UUID.randomUUID().toString().replace("-", "") + ".jpg";
        File source = new File(directory, token + ".part");
        File target = new File(directory, token);
        boolean saved = false;
        try {
            // A provider may return a non-seekable stream. Snapshot once for both decoder passes.
            copySource(uri, source);
            Bitmap preview = decode(source);
            try (FileOutputStream out = new FileOutputStream(target)) {
                if (!preview.compress(Bitmap.CompressFormat.JPEG, 88, out)) {
                    throw new IOException("Cannot encode receipt");
                }
            } finally {
                preview.recycle();
            }
            saved = true;
            return token;
        } finally {
            source.delete();
            if (!saved) target.delete();
        }
    }

    synchronized String cropBackground(String draft, double left, double top, double width, double height) throws IOException {
        if (draft == null || !TOKEN.matcher(draft).matches() || !(left >= 0 && top >= 0 && width > 0 && height > 0
                && left + width <= 1.00001 && top + height <= 1.00001)) throw new IOException("Invalid crop");
        Bitmap source = decode(new File(directory, draft));
        String token = UUID.randomUUID().toString().replace("-", "") + ".jpg";
        File target = new File(directory, token);
        boolean saved = false;
        Bitmap crop = null;
        try {
            int w = source.getWidth(), h = source.getHeight();
            int x = Math.min(w - 1, (int) Math.round(left * w));
            int y = Math.min(h - 1, (int) Math.round(top * h));
            crop = Bitmap.createBitmap(source, x, y,
                    Math.max(1, Math.min(w - x, (int) Math.round(width * w))),
                    Math.max(1, Math.min(h - y, (int) Math.round(height * h))));
            try (FileOutputStream out = new FileOutputStream(target)) {
                if (!crop.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                    throw new IOException("Cannot encode background image");
                }
            }
            saved = true;
            return token;
        } finally {
            if (crop != null && crop != source) crop.recycle();
            source.recycle();
            if (!saved) target.delete();
        }
    }

    synchronized Bitmap readBitmap(String token) throws IOException {
        if (token == null || !TOKEN.matcher(token).matches()) throw new IOException("Invalid receipt image");
        File file = new File(directory, token);
        if (!Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) throw new IOException("Receipt image is missing");
        return decode(file);
    }

    private void copySource(Uri uri, File source) throws IOException {
        try (InputStream in = resolver.openInputStream(uri);
             FileOutputStream out = new FileOutputStream(source)) {
            if (in == null) throw new IOException("Cannot read receipt");
            byte[] buffer = new byte[32768];
            int total = 0;
            int count;
            while ((count = in.read(buffer)) != -1) {
                total += count;
                if (total > SOURCE_LIMIT) throw new IOException("Receipt exceeds 40 MiB");
                out.write(buffer, 0, count);
            }
        }
    }

    private static Bitmap decode(File source) throws IOException {
        String path = source.getPath();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);
        int width = options.outWidth;
        int height = options.outHeight;
        if (width <= 0 || height <= 0) throw new IOException("Unsupported receipt image");

        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while ((long) width * height > MAX_PIXELS || Math.max(width, height) >= LONG_EDGE * 2) {
            options.inSampleSize *= 2;
            width = 1 + (width - 1) / 2;
            height = 1 + (height - 1) / 2;
        }
        Matrix transform = orientation(path);
        Bitmap bitmap = BitmapFactory.decodeFile(path, options);
        if (bitmap == null) throw new IOException("Cannot decode receipt");
        width = bitmap.getWidth();
        height = bitmap.getHeight();
        float scale = Math.min(1f, (float) LONG_EDGE / Math.max(width, height));
        if (transform.isIdentity() && scale == 1f && !bitmap.hasAlpha()) return bitmap;

        try {
            // Combine orientation and resizing in one pass. Transparent pixels become paper white.
            transform.postScale(scale, scale);
            RectF bounds = new RectF(0, 0, width, height);
            transform.mapRect(bounds);
            transform.postTranslate(-bounds.left, -bounds.top);
            Bitmap preview = Bitmap.createBitmap(Math.max(1, Math.round(bounds.width())),
                    Math.max(1, Math.round(bounds.height())), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(preview);
            canvas.drawColor(Color.WHITE);
            canvas.drawBitmap(bitmap, transform, new Paint(Paint.FILTER_BITMAP_FLAG));
            return preview;
        } finally {
            bitmap.recycle();
        }
    }

    private static Matrix orientation(String path) {
        Matrix matrix = new Matrix();
        int value;
        try {
            value = new ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
        } catch (IOException unsupportedMetadata) {
            return matrix;
        }
        switch (value) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: matrix.setScale(-1, 1); break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL: matrix.setScale(1, -1); break;
            case ExifInterface.ORIENTATION_ROTATE_90: matrix.setRotate(90); break;
            case ExifInterface.ORIENTATION_ROTATE_180: matrix.setRotate(180); break;
            case ExifInterface.ORIENTATION_ROTATE_270: matrix.setRotate(270); break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(90);
                matrix.postScale(1, -1);
                break;
        }
        return matrix;
    }

    WebResourceResponse open(String token) {
        if (token != null && TOKEN.matcher(token).matches()) {
            File file = new File(directory, token);
            try {
                if (Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)
                        && Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                    return new WebResourceResponse("image/jpeg", null, 200, "OK",
                            Collections.singletonMap("Cache-Control", "no-store"), new FileInputStream(file));
                }
            } catch (IOException | SecurityException unavailable) {
                // A deletion can race the WebView's image request.
            }
        }
        return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                Collections.singletonMap("Cache-Control", "no-store"), new ByteArrayInputStream(new byte[0]));
    }

    synchronized void prune(Set<String> retained) {
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)) return;
        File[] files = directory.listFiles();
        if (files == null) return;
        for (File file : files) {
            String name = file.getName();
            boolean partial = name.endsWith(".part");
            String token = partial ? name.substring(0, name.length() - 5) : name;
            if (TOKEN.matcher(token).matches() && (partial || !retained.contains(token))
                    && Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                file.delete();
            }
        }
    }
}
