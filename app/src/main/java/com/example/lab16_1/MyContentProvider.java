package com.example.lab16_1;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MyContentProvider extends ContentProvider {
    private SQLiteDatabase dbrw;

    @Override
    public boolean onCreate() {
        if (getContext() == null) return false;
        // 取得資料庫實體
        dbrw = new MyDBHelper(getContext()).getWritableDatabase();
        return true;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        // 取出其他應用程式給予的 book 資料
        if (values == null) return null;
        // 將資料新增於資料庫並回傳此筆紀錄的 Id
        long rowId = dbrw.insert("myTable", null, values);
        if (rowId == -1) return null; // 新增失敗（例如書名重複）
        // 回傳此筆紀錄的 Uri
        return Uri.parse("content://com.example.lab16/" + rowId);
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        // 取出其他應用程式要搜尋的書名及要更新的價格
        if (selection == null || values == null) return 0;
        // 更新特定書名的價格，並回傳被更新的紀錄筆數
        return dbrw.update("myTable", values, "book=?", new String[]{selection});
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        // 取出其他應用程式要刪除的書名
        if (selection == null) return 0;
        // 刪除特定書名，並回傳被刪除的紀錄筆數
        return dbrw.delete("myTable", "book=?", new String[]{selection});
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection,
                        @Nullable String selection, @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        // 取出其他應用程式要查詢的書名，若沒有書名則搜尋全部書籍
        String where = (selection == null) ? null : "book=?";
        String[] args = (selection == null) ? null : new String[]{selection};
        // 將搜尋完成的 Cursor 回傳
        return dbrw.query("myTable", null, where, args, null, null, null);
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }
}
