package com.encima;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MediaScanner {
    public static List<String> scanMedia(ContentResolver cr, Uri uri) {
        List<String> out = new ArrayList<>();
        if (cr == null || uri == null) return out;
        String[] proj = {MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE};
        try {
            Cursor c = cr.query(uri, proj, null, null, null);
            if (c != null) {
                try {
                    int ni = c.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
                    int si = c.getColumnIndex(MediaStore.MediaColumns.SIZE);
                    while (c.moveToNext() && out.size() < 40) {
                        String name = ni >= 0 ? c.getString(ni) : "archivo";
                        long sz = si >= 0 ? c.getLong(si) : 0L;
                        out.add(name + " (" + (sz / 1024) + " KB)");
                    }
                } finally {
                    c.close();
                }
            }
        } catch (Throwable t) {
            out.add("Error leyendo medios: " + t.getMessage());
        }
        return out;
    }

    public static List<String> scanApks() {
        List<String> out = new ArrayList<>();
        try {
            File dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (dl != null && dl.exists()) {
                File[] files = dl.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.isFile() && f.getName().toLowerCase().endsWith(".apk")) {
                            out.add(f.getName() + " (" + (f.length() / 1024) + " KB)");
                        }
                    }
                }
            }
        } catch (Throwable t) {
            out.add("Error leyendo APKs: " + t.getMessage());
        }
        return out;
    }
}
