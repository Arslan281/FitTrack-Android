package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiSyncActivity extends AppCompatActivity {

    private EditText titleInput, bodyInput;
    private Button postButton, fetchButton;
    private TextView postStatusText, errorText;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private ApiPostAdapter adapter;
    private List<ApiPost> postList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_api_sync);

        Toolbar toolbar = findViewById(R.id.apiToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        titleInput = findViewById(R.id.apiTitleInput);
        bodyInput = findViewById(R.id.apiBodyInput);
        postButton = findViewById(R.id.postApiButton);
        fetchButton = findViewById(R.id.fetchApiButton);
        postStatusText = findViewById(R.id.postStatusText);
        errorText = findViewById(R.id.apiErrorText);
        progressBar = findViewById(R.id.apiProgressBar);
        recyclerView = findViewById(R.id.apiRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApiPostAdapter(postList);
        recyclerView.setAdapter(adapter);

        fetchButton.setOnClickListener(v -> fetchRemotePosts());

        postButton.setOnClickListener(v -> submitSamplePost());

        fetchRemotePosts();
    }

    private void fetchRemotePosts() {
        progressBar.setVisibility(View.VISIBLE);
        errorText.setVisibility(View.GONE);

        ApiClient.getApiService().getPosts(10).enqueue(new Callback<List<ApiPost>>() {
            @Override
            public void onResponse(Call<List<ApiPost>> call, Response<List<ApiPost>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    postList = response.body();
                    adapter.updatePosts(postList);
                    Toast.makeText(ApiSyncActivity.this,
                            "Loaded " + postList.size() + " items from API",
                            Toast.LENGTH_SHORT).show();
                } else {
                    errorText.setText("HTTP Error: " + response.code());
                    errorText.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<ApiPost>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                errorText.setText("Network error: " + t.getLocalizedMessage());
                errorText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void submitSamplePost() {
        String title = titleInput.getText().toString().trim();
        String body = bodyInput.getText().toString().trim();

        if (title.isEmpty()) {
            titleInput.setError("Enter title");
            return;
        }

        if (body.isEmpty()) {
            bodyInput.setError("Enter details");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        postStatusText.setVisibility(View.GONE);

        ApiPost newPost = new ApiPost(title, body);

        ApiClient.getApiService().createPost(newPost).enqueue(new Callback<ApiPost>() {
            @Override
            public void onResponse(Call<ApiPost> call, Response<ApiPost> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    ApiPost created = response.body();
                    postStatusText.setText("✔ API POST Success (HTTP " + response.code() +
                            ")!\nCreated Record ID: " + created.getId() +
                            "\nTitle: " + created.getTitle());
                    postStatusText.setVisibility(View.VISIBLE);
                    titleInput.setText("");
                    bodyInput.setText("");
                    Toast.makeText(ApiSyncActivity.this, "POST Success! Simulated on remote server.", Toast.LENGTH_LONG).show();
                } else {
                    postStatusText.setText("HTTP Error: " + response.code());
                    postStatusText.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ApiPost> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                postStatusText.setText("Network failure: " + t.getLocalizedMessage());
                postStatusText.setVisibility(View.VISIBLE);
            }
        });
    }
}
