package com.example.ntusmartcampus;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PaymentSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        TextView txtPaymentId = findViewById(R.id.txtPaymentId);
        TextView txtPaymentSummary = findViewById(R.id.txtPaymentSummary);
        Button btnDone = findViewById(R.id.btnDone);

        String paymentId = getIntent().getStringExtra("payment_id");
        String paymentStatus = getIntent().getStringExtra("payment_status");
        String paymentMethod = getIntent().getStringExtra("payment_method");
        String paymentLast4 = getIntent().getStringExtra("payment_last4");

        txtPaymentId.setText("Payment ID: " + paymentId);
        txtPaymentSummary.setText(
                "Status: " + paymentStatus +
                        "\nMethod: " + paymentMethod +
                        "\nCard: •••• " + paymentLast4
        );

        btnDone.setOnClickListener(v -> finish());
    }
}