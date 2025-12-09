package com.customer.ponzo;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextMB, editTextMbps;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textSpeed2TimeResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextMB = findViewById(R.id.editTextMB);
        editTextMbps = findViewById(R.id.editTextMbps);
        btnCalc = findViewById(R.id.btnCalculateSpeed2Time);
        btnCopy = findViewById(R.id.btnCopySpeed2Time);
        btnShare = findViewById(R.id.btnShareSpeed2Time);
        btnReset = findViewById(R.id.btnResetSpeed2Time);
        resultCard = findViewById(R.id.resultCardSpeed2Time);
        textSpeed2TimeResult = findViewById(R.id.textSpeed2TimeResult);

        resultCard.setVisibility(View.VISIBLE);
        textSpeed2TimeResult.setText("Time needed will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSpeed2Time();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateSpeed2Time() {
        String mbStr = editTextMB.getText().toString().trim();
        String mbpsStr = editTextMbps.getText().toString().trim();

        if (mbStr.isEmpty() || mbpsStr.isEmpty()) {
            Toast.makeText(this, "Enter both file size and download speed.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double mb = Double.parseDouble(mbStr);
            double mbps = Double.parseDouble(mbpsStr);

            if (mb <= 0 || mbps <= 0) {
                Toast.makeText(this, "Values must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert Mbps to MBps (1 byte = 8 bits, so divide by 8)
            double mbPerSec = mbps / 8.0;
            double timeSec = mb / mbPerSec;
            double timeMin = timeSec / 60.0;

            String timeString = timeMin < 1.0
                    ? format.format(timeSec) + " seconds"
                    : format.format(timeMin) + " minutes";

            resultText = "Time needed: " + timeString;
            textSpeed2TimeResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Speed2Time Result", resultText);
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
        editTextMB.setText("");
        editTextMbps.setText("");
        resultText = "";
        textSpeed2TimeResult.setText("Time needed will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}