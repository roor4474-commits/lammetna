package com.lammetna.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

/* hands the one result picture to the app the player chooses to share with */
public class ShareProvider extends ContentProvider {
  private File file() { return new File(getContext().getCacheDir(), "result.png"); }
  @Override public boolean onCreate() { return true; }
  @Override public String getType(Uri uri) { return "image/png"; }
  @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
    return ParcelFileDescriptor.open(file(), ParcelFileDescriptor.MODE_READ_ONLY);
  }
  @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
    MatrixCursor c = new MatrixCursor(new String[]{"_display_name", "_size"});
    c.addRow(new Object[]{"jamaatna.png", file().length()});
    return c;
  }
  @Override public Uri insert(Uri uri, ContentValues values) { return null; }
  @Override public int delete(Uri uri, String selection, String[] args) { return 0; }
  @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
}
