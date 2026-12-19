package com.example.lab16_1;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private SQLiteDatabase dbrw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 取得資料庫實體
        dbrw = new MyDBHelper(this).getWritableDatabase();
        // 宣告 Adapter 並連結 ListView
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        ((ListView) findViewById(R.id.listView)).setAdapter(adapter);
        // 設定監聽器
        setListener();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbrw.close(); // 關閉資料庫
    }

    // 設定監聽器
    private void setListener() {
        EditText edBook = findViewById(R.id.edBook);
        EditText edPrice = findViewById(R.id.edPrice);

        ((Button) findViewById(R.id.btnInsert)).setOnClickListener(v -> {
            // 判斷是否有填入書名或價格
            if (edBook.length() < 1 || edPrice.length() < 1)
                showToast("欄位請勿留空");
            else {
                try {
                    // 新增一筆書籍紀錄於 myTable 資料表
                    dbrw.execSQL("INSERT INTO myTable(book, price) VALUES(?,?)",
                            new Object[]{edBook.getText().toString(), edPrice.getText().toString()});
                    showToast("新增:" + edBook.getText() + ",價格:" + edPrice.getText());
                    cleanEditText();
                } catch (Exception e) {
                    showToast("新增失敗:" + e);
                }
            }
        });

        ((Button) findViewById(R.id.btnUpdate)).setOnClickListener(v -> {
            // 判斷是否有填入書名或價格
            if (edBook.length() < 1 || edPrice.length() < 1)
                showToast("欄位請勿留空");
            else {
                try {
                    // 尋找相同書名的紀錄並更新 price 欄位的值
                    dbrw.execSQL("UPDATE myTable SET price = ? WHERE book LIKE ?",
                            new Object[]{edPrice.getText().toString(), edBook.getText().toString()});
                    showToast("更新:" + edBook.getText() + ",價格:" + edPrice.getText());
                    cleanEditText();
                } catch (Exception e) {
                    showToast("更新失敗:" + e);
                }
            }
        });

        ((Button) findViewById(R.id.btnDelete)).setOnClickListener(v -> {
            // 判斷是否有填入書名
            if (edBook.length() < 1)
                showToast("書名請勿留空");
            else {
                try {
                    // 從 myTable 資料表刪除相同書名的紀錄
                    dbrw.execSQL("DELETE FROM myTable WHERE book LIKE ?",
                            new Object[]{edBook.getText().toString()});
                    showToast("刪除:" + edBook.getText());
                    cleanEditText();
                } catch (Exception e) {
                    showToast("刪除失敗:" + e);
                }
            }
        });

        ((Button) findViewById(R.id.btnQuery)).setOnClickListener(v -> {
            // 若無輸入書名則查詢全部書籍，反之查詢該書名資料
            Cursor c;
            if (edBook.length() < 1)
                c = dbrw.rawQuery("SELECT * FROM myTable", null);
            else
                c = dbrw.rawQuery("SELECT * FROM myTable WHERE book LIKE ?",
                        new String[]{edBook.getText().toString()});

            c.moveToFirst(); // 從第一筆開始輸出
            items.clear(); // 清空舊資料
            showToast("共有" + c.getCount() + "筆資料");
            for (int i = 0; i < c.getCount(); i++) {
                // 加入新資料
                items.add("書名:" + c.getString(0) + "\t\t\t\t價格:" + c.getInt(1));
                c.moveToNext(); // 移動到下一筆
            }
            adapter.notifyDataSetChanged(); // 更新列表資料
            c.close(); // 關閉 Cursor
        });
    }

    // 建立 showToast 方法顯示 Toast 訊息
    private void showToast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    // 清空輸入的書名與價格
    private void cleanEditText() {
        ((EditText) findViewById(R.id.edBook)).setText("");
        ((EditText) findViewById(R.id.edPrice)).setText("");
    }
}
