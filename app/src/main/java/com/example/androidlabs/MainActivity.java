package com.example.androidlabs;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<String> todoList;
    private ArrayAdapter<String> adapter;
    private EditText editTextTodo;
    private Switch switchUrgent;
    private ListView listView;
    private TodoDatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTodo = findViewById(R.id.editTextTodo);
        switchUrgent = findViewById(R.id.switchUrgent);
        listView = findViewById(R.id.listView);
        Button buttonAdd = findViewById(R.id.buttonAdd);

        todoList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, todoList);
        listView.setAdapter(adapter);

        dbHelper = new TodoDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        loadTodosFromDatabase();

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String todoText = editTextTodo.getText().toString().trim();
                String urgency = switchUrgent.isChecked() ? "Urgent" : "Not Urgent";

                if (!todoText.isEmpty()) {
                    addTodoToDatabase(todoText, urgency);
                    todoList.add(todoText + " [" + urgency + "]");
                    adapter.notifyDataSetChanged();
                    editTextTodo.setText("");
                }
            }
        });

        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                String item = todoList.get(position);
                deleteTodoFromDatabase(item);
                todoList.remove(position);
                adapter.notifyDataSetChanged();
                return true;
            }
        });
    }

    private void loadTodosFromDatabase() {
        Cursor cursor = db.query(
                TodoDatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                null
        );

        printCursor(cursor);

        todoList.clear();
        while (cursor.moveToNext()) {
            String text = cursor.getString(cursor.getColumnIndexOrThrow(TodoDatabaseHelper.COLUMN_TODO));
            String urgency = cursor.getString(cursor.getColumnIndexOrThrow(TodoDatabaseHelper.COLUMN_URGENCY));
            todoList.add(text + " [" + urgency + "]");
        }

        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void addTodoToDatabase(String todoText, String urgency) {
        ContentValues values = new ContentValues();
        values.put(TodoDatabaseHelper.COLUMN_TODO, todoText);
        values.put(TodoDatabaseHelper.COLUMN_URGENCY, urgency);
        db.insert(TodoDatabaseHelper.TABLE_NAME, null, values);
    }

    private void deleteTodoFromDatabase(String item) {
        int bracketIndex = item.lastIndexOf(" [");
        if (bracketIndex != -1) {
            String todoText = item.substring(0, bracketIndex);
            db.delete(
                    TodoDatabaseHelper.TABLE_NAME,
                    TodoDatabaseHelper.COLUMN_TODO + " = ?",
                    new String[]{todoText}
            );
        }
    }

    private void printCursor(Cursor cursor) {
        Log.d("DB_DEBUG", "Database version: " + db.getVersion());
        Log.d("DB_DEBUG", "Number of columns: " + cursor.getColumnCount());

        String[] columnNames = cursor.getColumnNames();
        Log.d("DB_DEBUG", "Column names:");
        for (String name : columnNames) {
            Log.d("DB_DEBUG", "  " + name);
        }

        Log.d("DB_DEBUG", "Number of rows: " + cursor.getCount());

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            StringBuilder row = new StringBuilder("Row: ");
            for (int i = 0; i < cursor.getColumnCount(); i++) {
                row.append(cursor.getString(i)).append(" | ");
            }
            Log.d("DB_DEBUG", row.toString());
            cursor.moveToNext();
        }

        cursor.moveToFirst();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
        dbHelper.close();
    }
}