package com.example.tichdiemnhathuoc;

import android.os.Bundle;
import android.view.Menu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class Main extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar myToolbar = (Toolbar) findViewById(R.id.my_toolbar);
        setSupportActionBar(myToolbar); // Sets the Toolbar as the ActionBar
    }

    // Override onCreateOptionsMenu to inflate the menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.option_menu, menu); // Inflates your menu layout
        return true; // Return true to display the menu
    }

    // Handle menu item clicks
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        // Handle item selection
//        int id = item.getItemId();
//        if (id == R.id.action_search) {
//            // Handle search action
//            return true;
//        } else if (id == R.id.action_settings) {
//            // Handle settings action
//            return true;
//        }
//        return super.onOptionsItemSelected(item);
//    }
}
