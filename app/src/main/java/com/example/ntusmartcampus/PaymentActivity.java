package com.example.ntusmartcampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class PaymentActivity extends AppCompatActivity {

    private static final String PREFS = "payment_prefs";

    private TextView txtPaymentSummary;
    private TextView txtSavedCard;
    private LinearLayout layoutSavedCard;
    private LinearLayout layoutNewCardForm;

    private EditText etCardHolder, etCardNumber, etExpiry, etCvv;
    private CheckBox chkRememberCard;
    private Button btnUseSavedCard, btnUseNewCard, btnPayNow;

    private boolean usingSavedCard = false;
    private String savedLast4 = "";
    private String currentUid = "guest";

    public PaymentActivity() {}

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getUid() != null) {
            currentUid = user.getUid();
        }

        txtPaymentSummary = findViewById(R.id.txtPaymentSummary);
        txtSavedCard = findViewById(R.id.txtSavedCard);
        layoutSavedCard = findViewById(R.id.layoutSavedCard);
        layoutNewCardForm = findViewById(R.id.layoutNewCardForm);

        etCardHolder = findViewById(R.id.etCardHolder);
        etCardNumber = findViewById(R.id.etCardNumber);
        etExpiry = findViewById(R.id.etExpiry);
        etCvv = findViewById(R.id.etCvv);

        chkRememberCard = findViewById(R.id.chkRememberCard);
        btnUseSavedCard = findViewById(R.id.btnUseSavedCard);
        btnUseNewCard = findViewById(R.id.btnUseNewCard);
        btnPayNow = findViewById(R.id.btnPayNow);

        int totalItems = getIntent().getIntExtra("total_items", 0);
        double totalPrice = getIntent().getDoubleExtra("total_price", 0.0);

        txtPaymentSummary.setText(
                "Items: " + totalItems + " | Total: £" +
                        String.format(Locale.getDefault(), "%.2f", totalPrice)
        );

        setupFormatting();
        loadSavedCard();

        btnUseSavedCard.setOnClickListener(v -> {
            usingSavedCard = true;
            layoutNewCardForm.setVisibility(android.view.View.GONE);
            chkRememberCard.setVisibility(android.view.View.GONE);
            btnUseSavedCard.setVisibility(android.view.View.GONE);
            btnUseNewCard.setVisibility(android.view.View.VISIBLE);
            etCvv.setText("");
        });

        btnUseNewCard.setOnClickListener(v -> {
            usingSavedCard = false;
            layoutNewCardForm.setVisibility(android.view.View.VISIBLE);
            chkRememberCard.setVisibility(android.view.View.VISIBLE);
            btnUseSavedCard.setVisibility(android.view.View.VISIBLE);
            btnUseNewCard.setVisibility(android.view.View.GONE);
        });

        btnPayNow.setOnClickListener(v -> processPayment());
    }

    private String keyHolder() {
        return currentUid + "_saved_holder";
    }

    private String keyLast4() {
        return currentUid + "_saved_last4";
    }

    private String keyExpiry() {
        return currentUid + "_saved_expiry";
    }

    private void setupFormatting() {
        etCardNumber.addTextChangedListener(new TextWatcher() {
            private boolean editing;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (editing) return;
                editing = true;

                String digits = s.toString().replaceAll("\\s", "");
                if (digits.length() > 16) digits = digits.substring(0, 16);

                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < digits.length(); i++) {
                    if (i > 0 && i % 4 == 0) formatted.append(" ");
                    formatted.append(digits.charAt(i));
                }

                etCardNumber.setText(formatted.toString());
                etCardNumber.setSelection(etCardNumber.getText().length());
                editing = false;
            }
        });

        etExpiry.addTextChangedListener(new TextWatcher() {
            private boolean editing;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (editing) return;
                editing = true;

                String digits = s.toString().replaceAll("/", "");
                if (digits.length() > 4) digits = digits.substring(0, 4);

                String formatted;
                if (digits.length() >= 3) {
                    formatted = digits.substring(0, 2) + "/" + digits.substring(2);
                } else {
                    formatted = digits;
                }

                etExpiry.setText(formatted);
                etExpiry.setSelection(etExpiry.getText().length());
                editing = false;
            }
        });
    }

    private void loadSavedCard() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String holder = prefs.getString(keyHolder(), "");
        savedLast4 = prefs.getString(keyLast4(), "");
        String expiry = prefs.getString(keyExpiry(), "");

        if (!savedLast4.isEmpty() && !expiry.isEmpty()) {
            layoutSavedCard.setVisibility(android.view.View.VISIBLE);
            txtSavedCard.setText("Saved card: " + holder + " •••• " + savedLast4 + "  Exp " + expiry);
            btnUseNewCard.setVisibility(android.view.View.GONE);
        } else {
            layoutSavedCard.setVisibility(android.view.View.GONE);
            usingSavedCard = false;
        }
    }

    private void processPayment() {
        String cvv = etCvv.getText().toString().trim();
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        long paymentTime = System.currentTimeMillis();

        if (usingSavedCard) {
            if (!isValidCvv(cvv)) {
                etCvv.setError("Enter valid 3-digit CVV");
                etCvv.requestFocus();
                return;
            }

            returnPaymentResult(paymentId, paymentTime, savedLast4);
            return;
        }

        String holder = etCardHolder.getText().toString().trim();
        String cardNumber = etCardNumber.getText().toString().replaceAll("\\s", "");
        String expiry = etExpiry.getText().toString().trim();

        if (holder.isEmpty()) {
            etCardHolder.setError("Enter card holder name");
            etCardHolder.requestFocus();
            return;
        }

        if (!cardNumber.matches("\\d{16}")) {
            etCardNumber.setError("Enter valid 16-digit card number");
            etCardNumber.requestFocus();
            return;
        }

        if (!isValidExpiry(expiry)) {
            etExpiry.setError("Enter valid future expiry as MM/YY");
            etExpiry.requestFocus();
            return;
        }

        if (!isValidCvv(cvv)) {
            etCvv.setError("Enter valid 3-digit CVV");
            etCvv.requestFocus();
            return;
        }

        if (chkRememberCard.isChecked()) {
            saveRememberedCard(holder, cardNumber, expiry);
        }

        String last4 = cardNumber.substring(cardNumber.length() - 4);
        returnPaymentResult(paymentId, paymentTime, last4);
    }

    private void returnPaymentResult(String paymentId, long paymentTime, String last4) {
        Intent result = new Intent();
        result.putExtra("payment_id", paymentId);
        result.putExtra("payment_status", "Paid");
        result.putExtra("payment_method", "Card");
        result.putExtra("payment_time", paymentTime);
        result.putExtra("payment_last4", last4);

        setResult(RESULT_OK, result);
        finish();
    }

    private boolean isValidCvv(String cvv) {
        return cvv.matches("\\d{3}");
    }

    private boolean isValidExpiry(String expiry) {
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) return false;

        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = Integer.parseInt(expiry.substring(3, 5));

        Calendar now = Calendar.getInstance();
        int currentYear = now.get(Calendar.YEAR) % 100;
        int currentMonth = now.get(Calendar.MONTH) + 1;

        return year > currentYear || (year == currentYear && month >= currentMonth);
    }

    private void saveRememberedCard(String holder, String cardNumber, String expiry) {
        String last4 = cardNumber.substring(cardNumber.length() - 4);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit()
                .putString(keyHolder(), holder)
                .putString(keyLast4(), last4)
                .putString(keyExpiry(), expiry)
                .apply();
    }
}