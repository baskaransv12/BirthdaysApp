package com.example.confetti;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class AddItemsActivity extends AppCompatActivity {
    private TextView dialogTitle;
    private Button btnSave;
    private Birthday bd;
    private TextInputEditText editName;
    private TextInputEditText editDate;
    private ShapeableImageView editPhoto;
    private byte[] selectedPhotoBytes = null;
    private int birthdayId = -1;
    private boolean isEditMode = false;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        Bitmap bitmap = ImageUtils.handleSamplingAndRotationBitmap(this, imageUri);
                        editPhoto.setImageBitmap(bitmap);
                        selectedPhotoBytes = ImageUtils.bitmapToByteArray(bitmap);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.dailog_add_edit);

        dialogTitle  = findViewById(R.id.dialogTitle);
        editPhoto = findViewById(R.id.editPhoto);
        editName = findViewById(R.id.editName);
        editDate = findViewById(R.id.editDate);
        btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        dialogTitle.setText("Add New Birthday");
        btnSave.setText("Save Birthday");

        // Check for edit mode
        birthdayId = getIntent().getIntExtra("birthday_id", -1);
        if (birthdayId != -1) {
            isEditMode = true;
            dialogTitle.setText("Edit Birthday");
            btnSave.setText("Update Birthday");
            loadBirthdayData(birthdayId);
        }

        editDate.setOnClickListener(v -> showDatePicker(editDate));
        editPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveOrUpdateBirthday());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadBirthdayData(int id) {
        new Thread(() -> {
            Birthday birthday = BDDbClass.getInstance(this).birthdayDao().getBirthdayById(id);
            if (birthday != null) {
                runOnUiThread(() -> {
                    editName.setText(birthday.getName());
                    editDate.setText(birthday.getDob());
                    if (birthday.getPhoto() != null) {
                        selectedPhotoBytes = birthday.getPhoto();
                        editPhoto.setImageBitmap(ImageUtils.byteArrayToBitmap(selectedPhotoBytes));
                    }
                });
            }
        }).start();
    }

    private void showDatePicker(TextInputEditText dateField) {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Birthday")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");

        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            calendar.setTimeInMillis(selection);
            SimpleDateFormat format = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            dateField.setText(format.format(calendar.getTime()));
        });
    }

    public void saveOrUpdateBirthday() {
        String name = editName.getText().toString().trim();
        String date = editDate.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        BDDbClass db = BDDbClass.getInstance(getApplicationContext());
        
        new Thread(() -> {
            if (isEditMode) {
                Birthday existingBirthday = db.birthdayDao().getBirthdayById(birthdayId);
                if (existingBirthday != null) {
                    existingBirthday.setName(name);
                    existingBirthday.setDob(date);
                    existingBirthday.setPhoto(selectedPhotoBytes);
                    db.birthdayDao().update(existingBirthday);
                    
                    // Reschedule notification
                    NotificationHelper.cancelBirthdayNotification(getApplicationContext(), birthdayId);
                    NotificationHelper.scheduleBirthdayNotification(getApplicationContext(), name, date, birthdayId);
                    
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Birthday updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            } else {
                bd = new Birthday(name, date, selectedPhotoBytes);
                long id = db.birthdayDao().insert(bd);
                NotificationHelper.scheduleBirthdayNotification(getApplicationContext(), name, date, (int) id);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Birthday added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();
    }
}
