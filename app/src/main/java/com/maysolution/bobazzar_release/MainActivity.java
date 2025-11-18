package com.maysolution.bobazzar_release;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputCarPrice, inputDownPayment, inputInterest, inputYears;
    private AppCompatButton btnCalculate, btnCopyResult, btnShareResult, btnResetResult;
    private CardView cardAutoPayResult;
    private TextView textEMIResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputCarPrice = findViewById(R.id.inputCarPrice);
        inputDownPayment = findViewById(R.id.inputDownPayment);
        inputInterest = findViewById(R.id.inputInterest);
        inputYears = findViewById(R.id.inputYears);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopyResult = findViewById(R.id.btnCopyResult);
        btnShareResult = findViewById(R.id.btnShareResult);
        btnResetResult = findViewById(R.id.btnResetResult);
        cardAutoPayResult = findViewById(R.id.cardAutoPayResult);
        textEMIResult = findViewById(R.id.textEMIResult);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLoan();
            }
        });

        btnCopyResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResultToClipboard();
            }
        });

        btnShareResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnResetResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetResult();
            }
        });
    }

    private void calculateLoan() {
        String priceStr = inputCarPrice.getText().toString().trim();
        String dpStr = inputDownPayment.getText().toString().trim();
        String intStr = inputInterest.getText().toString().trim();
        String yrsStr = inputYears.getText().toString().trim();

        if (TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(dpStr) ||
                TextUtils.isEmpty(intStr) || TextUtils.isEmpty(yrsStr)) {
            Toast.makeText(this, "Please enter all values.", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        double down = Double.parseDouble(dpStr);
        double rate = Double.parseDouble(intStr);
        int years = Integer.parseInt(yrsStr);
        if (down > price || price <= 0 || rate < 0 || years <= 0) {
            Toast.makeText(this, "Invalid values.", Toast.LENGTH_SHORT).show();
            return;
        }

        double principal = price - down;
        if (principal <= 0 || rate == 0) {
            Toast.makeText(this, "No valid loan amount or interest rate.", Toast.LENGTH_SHORT).show();
            return;
        }

        double monthlyRate = rate / 12 / 100;
        int months = years * 12;

        double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, months))
                / (Math.pow(1 + monthlyRate, months) - 1);

        DecimalFormat df = new DecimalFormat("#,##0.00");
        StringBuilder breakdown = new StringBuilder();
        breakdown.append("Monthly EMI: ").append(df.format(emi)).append("\n\n");
        breakdown.append("Yearly Breakdown:\n");

        double outstanding = principal;
        for (int i = 1; i <= years; i++) {
            double yearlyInterest = 0, yearlyPrincipal = 0;
            for (int m = 1; m <= 12; m++) {
                double interestForMonth = outstanding * monthlyRate;
                double principalForMonth = emi - interestForMonth;
                yearlyInterest += interestForMonth;
                yearlyPrincipal += principalForMonth;
                outstanding -= principalForMonth;
                if (outstanding < 0) outstanding = 0;
            }
            breakdown.append("Year ").append(i)
                    .append(": Interest ").append(df.format(yearlyInterest))
                    .append(", Principal ").append(df.format(yearlyPrincipal)).append("\n");
        }

        textEMIResult.setText(breakdown.toString());
        cardAutoPayResult.setVisibility(View.VISIBLE);
    }

    private void copyResultToClipboard() {
        String result = textEMIResult.getText().toString();
        if (result.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("AutoPay Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textEMIResult.getText().toString();
        if (result.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, result);
        startActivity(Intent.createChooser(shareIntent, "Share AutoPay Result"));
    }

    private void resetResult() {
        textEMIResult.setText("EMI & yearly breakdown will appear here");
        cardAutoPayResult.setVisibility(View.GONE);
    }
}