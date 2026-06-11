package com.example.androidlabs;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private List<TodoItem> todoList = new ArrayList<>();
    private TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView listView = findViewById(R.id.listView);
        EditText editTextTodo = findViewById(R.id.editTextTodo);
        Switch switchUrgent = findViewById(R.id.switchUrgent);
        Button buttonAdd = findViewById(R.id.buttonAdd);

        adapter = new TodoAdapter(this, todoList);
        listView.setAdapter(adapter);

        buttonAdd.setOnClickListener(v -> {
            String text = editTextTodo.getText().toString();
            if (!text.trim().isEmpty()) {
                boolean isUrgent = switchUrgent.isChecked();
                todoList.add(new TodoItem(text, isUrgent));
                editTextTodo.setText("");
                switchUrgent.setChecked(false);
                adapter.notifyDataSetChanged();
            }
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(getString(R.string.delete_title))
                    .setMessage(getString(R.string.delete_message) + " " + position)
                    .setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                        todoList.remove(position);
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton(getString(R.string.no), (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();
            return true;
        });
    }
}