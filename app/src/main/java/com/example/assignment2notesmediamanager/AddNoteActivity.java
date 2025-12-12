package com.example.assignment2notesmediamanager;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddNoteActivity extends AppCompatActivity {

    EditText etTitle, etContent;
    ImageView imgMedia;
    VideoView videoMedia;
    Button btnPick, btnSave;
    String mediaUri = null;
    AppDatabase db;


    ActivityResultLauncher<Intent> mediaPicker;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_note);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        imgMedia = findViewById(R.id.imgMedia);
        videoMedia = findViewById(R.id.videoMedia);
        btnPick = findViewById(R.id.btnPick);
        btnSave = findViewById(R.id.btnSave);


        db = AppDatabase.getInstance(this);

        mediaPicker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {

                    Uri uri = result.getData().getData();

                    if (uri != null) {
                        mediaUri = uri.toString();

                        final int flags = (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                        getContentResolver().takePersistableUriPermission(uri, flags);

                        if (isImage(uri)) {
                            imgMedia.setVisibility(View.VISIBLE);
                            videoMedia.setVisibility(View.GONE);
                            imgMedia.setImageURI(uri);
                        } else {
                            imgMedia.setVisibility(View.GONE);
                            videoMedia.setVisibility(View.VISIBLE);
                            videoMedia.setVideoURI(uri);
                            videoMedia.start();
                        }
                    }
                }
            }
        });


        btnPick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            mediaPicker.launch(intent);
        });


        btnSave.setOnClickListener(v -> {
            String t = etTitle.getText().toString().trim();
            String c = etContent.getText().toString().trim();
            Note n = new Note();
            n.title = t;
            n.content = c;
            n.mediaUri = mediaUri;
            db.noteDao().insert(n);
            finish();
        });
    }

    private boolean isImage(Uri uri) {
        String s = uri.toString().toLowerCase();
        return s.contains("image") || s.endsWith(".jpg") || s.endsWith(".png") || s.endsWith(".jpeg");
    }
}