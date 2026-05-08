package com.example.confetti;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView birthdayRecyclerView;
    BdAdapterClass bdAdapter;
    List<Birthday> bdList;
private FloatingActionButton btnAdd;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        birthdayRecyclerView = findViewById(R.id.birthdayRecyclerView);
        bdList = new ArrayList<>();
        birthdayRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Initialize adapter with delete listener and long click listener for editing
        bdAdapter = new BdAdapterClass(bdList, (birthday, position) -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Birthday")
                    .setMessage("Are you sure you want to delete " + birthday.getName() + "'s birthday?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Handle delete on background thread
                        new Thread(() -> {
                            BDDbClass.getInstance(getApplicationContext()).birthdayDao().delete(birthday);
                            NotificationHelper.cancelBirthdayNotification(getApplicationContext(), birthday.id);
                            runOnUiThread(() -> {
                                bdList.remove(position);
                                bdAdapter.notifyItemRemoved(position);
                                Toast.makeText(MainActivity.this, "Birthday Deleted", Toast.LENGTH_SHORT).show();
                            });
                        }).start();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }, (birthday, position) -> {
            // Handle edit on long click
            Intent intent = new Intent(MainActivity.this, AddItemsActivity.class);
            intent.putExtra("birthday_id", birthday.id);
            startActivity(intent);
        });

        birthdayRecyclerView.setAdapter(bdAdapter);
        refreshData();

        btnAdd=  findViewById(R.id.fabAdd);

        btnAdd.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View view) {
               startActivity(new Intent(MainActivity.this, AddItemsActivity.class));
           }
       });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear_all) {
            showClearAllDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showClearAllDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Clear All Birthdays")
                .setMessage("Are you sure you want to delete all records? This will also fix crashes caused by large images.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    new Thread(() -> {
                        BDDbClass.getInstance(getApplicationContext()).birthdayDao().deleteAllBirthdays();
                        runOnUiThread(() -> {
                            refreshData();
                            Toast.makeText(this, "All records cleared", Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshData() {
        BDDbClass db = BDDbClass.getInstance(getApplicationContext());
        new Thread(() -> {
            List<Birthday> freshList = db.birthdayDao().getAllBirthdays();
            runOnUiThread(() -> {
                bdList.clear();
                bdList.addAll(freshList);
                bdAdapter.notifyDataSetChanged();
            });
        }).start();
    }
}