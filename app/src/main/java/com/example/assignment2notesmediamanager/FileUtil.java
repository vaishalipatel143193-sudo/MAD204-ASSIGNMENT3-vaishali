package com.example.assignment2notesmediamanager;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;

public class FileUtil {
    public static void saveTitles(Context ctx, List<Note> notes) {
        try (FileOutputStream fos = ctx.openFileOutput("backup.txt", Context.MODE_PRIVATE)) {
            StringBuilder sb = new StringBuilder();
            for (Note n : notes) sb.append(n.title == null ? "" : n.title).append(' ');
            fos.write(sb.toString().getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static String readTitles(Context ctx) {
        try (FileInputStream fis = ctx.openFileInput("backup.txt")) {
            byte[] b = new byte[fis.available()];
            fis.read(b);
            return new String(b);
        } catch (Exception e) {
            return "";
        }
    }
}