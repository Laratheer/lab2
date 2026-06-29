package com.example.androidlabs;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<JSONObject> characters = new ArrayList<>();
    CharacterAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        adapter = new CharacterAdapter();
        listView.setAdapter(adapter);

        new FetchCharacters().execute();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject character = characters.get(position);

                Bundle bundle = new Bundle();
                bundle.putString("name",       character.getString("name"));
                bundle.putString("height",     character.getString("height"));
                bundle.putString("mass",       character.getString("mass"));
                bundle.putString("birth_year", character.getString("birth_year"));
                bundle.putString("eye_color",  character.getString("eye_color"));
                bundle.putString("gender",     character.getString("gender"));

                // If fragmentContainer exists we are on a tablet, otherwise phone
                View fragmentContainer = findViewById(R.id.fragmentContainer);

                if (fragmentContainer == null) {
                    // PHONE: open EmptyActivity
                    Intent intent = new Intent(this, EmptyActivity.class);
                    intent.putExtras(bundle);
                    startActivity(intent);
                } else {
                    // TABLET: load fragment directly beside the list
                    DetailsFragment fragment = new DetailsFragment();
                    fragment.setArguments(bundle);
                    FragmentManager fm = getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.fragmentContainer, fragment);
                    ft.commit();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    class FetchCharacters extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                URL url = new URL("https://swapi.dev/api/people/?format=json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                InputStream stream = conn.getInputStream();
                String responseText = new String(stream.readAllBytes());
                conn.disconnect();

                JSONArray results = new JSONObject(responseText).getJSONArray("results");
                for (int i = 0; i < results.length(); i++) {
                    characters.add(results.getJSONObject(i));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void unused) {
            adapter.notifyDataSetChanged();
        }
    }

    class CharacterAdapter extends BaseAdapter {

        @Override
        public int getCount() { return characters.size(); }

        @Override
        public Object getItem(int position) { return characters.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView tv = new TextView(MainActivity.this);
            tv.setTextSize(20);
            tv.setPadding(16, 16, 16, 16);
            try {
                tv.setText(characters.get(position).getString("name"));
            } catch (Exception e) {
                tv.setText("Unknown");
            }
            return tv;
        }
    }
}