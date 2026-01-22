package com.hungrybear6856.sh3beat;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextEmailsPending, editTextTime;
    private AppCompatButton btnCalcTarget, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextEmailsPending = findViewById(R.id.editTextEmailsPending);
        editTextTime = findViewById(R.id.editTextTime);
        btnCalcTarget = findViewById(R.id.btnCalcTarget);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Emails/min target will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalcTarget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTarget();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateTarget() {
        String emailsStr = editTextEmailsPending.getText().toString().trim();
        String timeStr = editTextTime.getText().toString().trim();

        if (emailsStr.isEmpty() || timeStr.isEmpty()) {
            Toast.makeText(this, "Enter both emails pending and time available.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int emails = Integer.parseInt(emailsStr);
            int minutes = Integer.parseInt(timeStr);

            if (emails <= 0 || minutes <= 0) {
                resultText = "Both values must be positive.";
            } else {
                double target = (double) emails / minutes;
                resultText = String.format("Target: %.2f emails/minute", target);
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("InboxSprint Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextEmailsPending.setText("");
        editTextTime.setText("");
        resultText = "";
        textResult.setText("Emails/min target will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}