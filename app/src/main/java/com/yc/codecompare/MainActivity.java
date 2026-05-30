package com.yc.codecompare;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private EditText etCode1, etCode2;
    private ImageButton btnClear1, btnClear2;
    private MaterialButton btnScan1, btnScan2, btnClearAll;
    private ImageView ivStatus1, ivStatus2, ivResultIcon;
    private LinearLayout resultCard;
    private TextView tvResultText;
    private BurstAnimationView burstView;

    private String code1 = "";
    private String code2 = "";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable compareRunnable;

    private final ActivityResultLauncher<Intent> scanLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String scanResult = result.getData().getStringExtra(ScanActivity.EXTRA_SCAN_RESULT);
                    int scanTarget = result.getData().getIntExtra(ScanActivity.EXTRA_SCAN_TARGET, ScanActivity.SCAN_TARGET_CODE_1);

                    if (scanTarget == ScanActivity.SCAN_TARGET_CODE_1) {
                        code1 = scanResult;
                        etCode1.setText(code1);
                    } else {
                        code2 = scanResult;
                        etCode2.setText(code2);
                    }
                    updateInputUI();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListeners();
        updateInputUI();
    }

    private void initViews() {
        etCode1 = findViewById(R.id.etCode1);
        etCode2 = findViewById(R.id.etCode2);
        btnClear1 = findViewById(R.id.btnClear1);
        btnClear2 = findViewById(R.id.btnClear2);
        btnScan1 = findViewById(R.id.btnScan1);
        btnScan2 = findViewById(R.id.btnScan2);
        btnClearAll = findViewById(R.id.btnClearAll);
        ivStatus1 = findViewById(R.id.ivStatus1);
        ivStatus2 = findViewById(R.id.ivStatus2);
        resultCard = findViewById(R.id.resultCard);
        ivResultIcon = findViewById(R.id.ivResultIcon);
        tvResultText = findViewById(R.id.tvResultText);
        burstView = findViewById(R.id.burstView);
    }

    private void setupListeners() {
        // Code 1 input - 自动对比
        etCode1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                code1 = s.toString().trim();
                scheduleAutoCompare();
                updateInputUI();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Code 2 input - 自动对比
        etCode2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                code2 = s.toString().trim();
                scheduleAutoCompare();
                updateInputUI();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear buttons
        btnClear1.setOnClickListener(v -> {
            code1 = "";
            etCode1.setText("");
            updateInputUI();
            scheduleAutoCompare();
        });

        btnClear2.setOnClickListener(v -> {
            code2 = "";
            etCode2.setText("");
            updateInputUI();
            scheduleAutoCompare();
        });

        // Scan buttons
        btnScan1.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScanActivity.class);
            intent.putExtra(ScanActivity.EXTRA_SCAN_TARGET, ScanActivity.SCAN_TARGET_CODE_1);
            scanLauncher.launch(intent);
        });

        btnScan2.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScanActivity.class);
            intent.putExtra(ScanActivity.EXTRA_SCAN_TARGET, ScanActivity.SCAN_TARGET_CODE_2);
            scanLauncher.launch(intent);
        });

        // Clear all button
        btnClearAll.setOnClickListener(v -> clearAll());
    }

    /**
     * 延迟300ms自动对比，避免输入过程中频繁触发
     */
    private void scheduleAutoCompare() {
        if (compareRunnable != null) {
            handler.removeCallbacks(compareRunnable);
        }
        compareRunnable = () -> performCompare();
        handler.postDelayed(compareRunnable, 300);
    }

    private void updateInputUI() {
        // Update clear buttons visibility
        btnClear1.setVisibility(code1.isEmpty() ? View.GONE : View.VISIBLE);
        btnClear2.setVisibility(code2.isEmpty() ? View.GONE : View.VISIBLE);

        // Update status icons and input backgrounds
        if (code1.isEmpty()) {
            ivStatus1.setVisibility(View.INVISIBLE);
            etCode1.setBackgroundResource(R.drawable.bg_input);
        } else {
            ivStatus1.setVisibility(View.VISIBLE);
            etCode1.setBackgroundResource(R.drawable.bg_input_filled);
        }

        if (code2.isEmpty()) {
            ivStatus2.setVisibility(View.INVISIBLE);
            etCode2.setBackgroundResource(R.drawable.bg_input);
        } else {
            ivStatus2.setVisibility(View.VISIBLE);
            etCode2.setBackgroundResource(R.drawable.bg_input_filled);
        }
    }

    private void performCompare() {
        boolean bothFilled = !code1.isEmpty() && !code2.isEmpty();

        if (!bothFilled) {
            // 任一为空，重置为等待状态
            resetResultCard();
            return;
        }

        boolean isMatch = code1.equals(code2);

        if (isMatch) {
            resultCard.setBackgroundResource(R.drawable.bg_result_match);
            ivResultIcon.setImageResource(R.drawable.ic_result_success);
            tvResultText.setText(R.string.result_match);
            tvResultText.setTextColor(getColor(R.color.success));
        } else {
            resultCard.setBackgroundResource(R.drawable.bg_result_mismatch);
            ivResultIcon.setImageResource(R.drawable.ic_result_error);
            tvResultText.setText(R.string.result_mismatch);
            tvResultText.setTextColor(getColor(R.color.error));
        }

        // 播放图标缩放动画
        Animation iconAnim = AnimationUtils.loadAnimation(this, R.anim.anim_success);
        ivResultIcon.startAnimation(iconAnim);

        // 播放气泡炸裂粒子动画
        burstView.startBurst(isMatch);
    }

    private void resetResultCard() {
        resultCard.setBackgroundResource(R.drawable.bg_result_waiting);
        ivResultIcon.setImageResource(R.drawable.ic_result_waiting);
        tvResultText.setText(R.string.result_waiting);
        tvResultText.setTextColor(getColor(R.color.text_secondary));
    }

    private void clearAll() {
        code1 = "";
        code2 = "";
        etCode1.setText("");
        etCode2.setText("");
        resetResultCard();
        updateInputUI();
    }
}
