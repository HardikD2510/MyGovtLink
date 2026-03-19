package com.example.mygovtlink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Random;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etPhone, etOtp;
    private TextInputLayout tilOtp;
    private MaterialButton btnSendOtp, btnLogin;
    private TextView tvSubtitle;
    private String generatedOtp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etPhone = findViewById(R.id.etPhone);
        etOtp = findViewById(R.id.etOtp);
        tilOtp = findViewById(R.id.tilOtp);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnLogin = findViewById(R.id.btnLogin);
        tvSubtitle = findViewById(R.id.tvSubtitle);

        btnSendOtp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String phone = etPhone.getText().toString().trim();

                if (phone.length() != 10) {
                    etPhone.setError("Please enter a valid 10-digit phone number");
                    return;
                }

                // Simulate sending OTP
                if (phone.equals("8307666724")) {
                    generatedOtp = "140106";
                    Toast.makeText(LoginActivity.this, "OTP sent to your number", Toast.LENGTH_SHORT).show();
                } else {
                    generatedOtp = generateRandomOtp();
                    showOtpDialog(generatedOtp);
                }

                // Update UI for OTP entry
                tilOtp.setVisibility(View.VISIBLE);
                btnLogin.setVisibility(View.VISIBLE);
                btnSendOtp.setVisibility(View.GONE);
                etPhone.setEnabled(false);
                tvSubtitle.setText("OTP sent to +91 " + phone);
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredOtp = etOtp.getText().toString().trim();

                if (enteredOtp.isEmpty()) {
                    etOtp.setError("Enter OTP");
                    return;
                }

                if (enteredOtp.equals(generatedOtp)) {
                    // Success
                    Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                    
                    // Save Phone number
                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    prefs.edit().putString("phone", etPhone.getText().toString().trim()).apply();

                    startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                    finish();
                } else {
                    // Error Handling
                    etOtp.setError("Invalid OTP. Please try again.");
                    Toast.makeText(LoginActivity.this, "Authentication Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private String generateRandomOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    private void showOtpDialog(String otp) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("OTP Received")
                .setMessage("Your OTP for login is: " + otp)
                .setPositiveButton("OK", null)
                .show();
    }
}
