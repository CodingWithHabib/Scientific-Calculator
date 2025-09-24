package com.example.scientificcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.view.animation.ScaleAnimation;
import android.view.animation.Animation;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.LoadAdError;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private Switch switchDegRad;
    private String lastAnswer = "0";

    private AdView adView;
    private InterstitialAd mInterstitialAd;

    // All scientific buttons
    private int[] sciButtons = {
            R.id.btnSin, R.id.btnCos, R.id.btnTan,
            R.id.btnAsin, R.id.btnAcos, R.id.btnAtan,
            R.id.btnLog, R.id.btnLn,
            R.id.btnExp, R.id.btnAbs, R.id.btnFact,
            R.id.btnPi, R.id.btnE, R.id.btnSqrt, R.id.btnPow, R.id.btnPercent, R.id.btnRecip
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        switchDegRad = findViewById(R.id.switchDegRad);
        Button btnMore = findViewById(R.id.btnMore);
        View gridScientific = findViewById(R.id.gridScientific);

        // Initialize AdMob
        MobileAds.initialize(this, initializationStatus -> {});
        adView = findViewById(R.id.adView);
        adView.loadAd(new AdRequest.Builder().build());

        // Load interstitial
        loadInterstitialAd();

        // Orientation handling
        int orientation = getResources().getConfiguration().orientation;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            gridScientific.setVisibility(View.VISIBLE);
            btnMore.setVisibility(View.GONE);
        } else {
            gridScientific.setVisibility(View.GONE);
            btnMore.setVisibility(View.VISIBLE);
            btnMore.setOnClickListener(v -> {
                if (gridScientific.getVisibility() == View.GONE) {
                    gridScientific.setVisibility(View.VISIBLE);
                } else {
                    gridScientific.setVisibility(View.GONE);
                }
            });
        }

        setNumericOnClickListener();
        setOperatorOnClickListener();
    }

    private void setNumericOnClickListener() {
        int[] numericButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot, R.id.btnPi, R.id.btnE
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            animateButton(b);
            String current = tvExpression.getText().toString();
            int id = b.getId();

            if (id == R.id.btnPi) current += "π";
            else if (id == R.id.btnE) current += "e";
            else current += b.getText().toString();

            tvExpression.setText(current);
        };

        for (int id : numericButtons) {
            View btn = findViewById(id);
            if (btn != null) btn.setOnClickListener(listener);
        }
    }

    private void setOperatorOnClickListener() {
        int[] operatorButtons = {
                R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv,
                R.id.btnOpen, R.id.btnClose, R.id.btnPercent,
                R.id.btnPow, R.id.btnSqrt, R.id.btnRecip,
                R.id.btnAbs, R.id.btnFact, R.id.btnExp,
                R.id.btnSin, R.id.btnCos, R.id.btnTan,
                R.id.btnAsin, R.id.btnAcos, R.id.btnAtan,
                R.id.btnLog, R.id.btnLn
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            animateButton(b);
            String current = tvExpression.getText().toString();
            int id = b.getId();

            if (id == R.id.btnSqrt) current += "sqrt(";
            else if (id == R.id.btnPow) current += "^";
            else if (id == R.id.btnPercent) current += "/100";
            else if (id == R.id.btnRecip) current += "1/(";
            else if (id == R.id.btnAbs) current += "abs(";
            else if (id == R.id.btnFact) current += "fact(";
            else if (id == R.id.btnExp) current += "exp(";
            else if (id == R.id.btnSin) current += "sin(";
            else if (id == R.id.btnCos) current += "cos(";
            else if (id == R.id.btnTan) current += "tan(";
            else if (id == R.id.btnAsin) current += "asin(";
            else if (id == R.id.btnAcos) current += "acos(";
            else if (id == R.id.btnAtan) current += "atan(";
            else if (id == R.id.btnLog) current += "log10(";
            else if (id == R.id.btnLn) current += "log(";
            else current += b.getText().toString();

            tvExpression.setText(current);
        };

        for (int id : operatorButtons) {
            View btn = findViewById(id);
            if (btn != null) btn.setOnClickListener(listener);
        }

        // Clear
        View btnClear = findViewById(R.id.btnClear);
        if (btnClear != null) btnClear.setOnClickListener(v -> {
            animateButton((Button) v);
            tvExpression.setText("");
            tvResult.setText("");
        });

        // Backspace
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> {
            animateButton((Button) v);
            String exp = tvExpression.getText().toString();
            if (!exp.isEmpty()) tvExpression.setText(exp.substring(0, exp.length() - 1));
        });

        // Equals
        View btnEquals = findViewById(R.id.btnEquals);
        if (btnEquals != null) btnEquals.setOnClickListener(v -> {
            animateButton((Button) v);
            evaluateExpression();
            // Show interstitial ad if loaded
            if (mInterstitialAd != null) mInterstitialAd.show(MainActivity.this);
            loadInterstitialAd(); // preload next
        });
    }

    private void animateButton(Button b) {
        ScaleAnimation scale = new ScaleAnimation(
                1f, 0.9f, 1f, 0.9f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        scale.setDuration(50);
        scale.setRepeatCount(1);
        scale.setRepeatMode(Animation.REVERSE);
        b.startAnimation(scale);
    }

    private long factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    private void evaluateExpression() {
        try {
            String exp = tvExpression.getText().toString();

            exp = exp.replace("×", "*");
            exp = exp.replace("÷", "/");
            exp = exp.replace("−", "-");
            exp = exp.replace("π", String.valueOf(Math.PI));
            exp = exp.replace("e", String.valueOf(Math.E));
            exp = exp.replace("Ans", lastAnswer);

            Function factorialFunc = new Function("fact", 1) {
                @Override
                public double apply(double... args) {
                    return factorial((int) args[0]);
                }
            };

            Function rad = new Function("rad", 1) {
                @Override
                public double apply(double... args) {
                    return Math.toRadians(args[0]);
                }
            };

            if (switchDegRad != null && switchDegRad.isChecked()) {
                exp = exp.replaceAll("sin\\(", "sin(rad(");
                exp = exp.replaceAll("cos\\(", "cos(rad(");
                exp = exp.replaceAll("tan\\(", "tan(rad(");
            }

            Expression expression = new ExpressionBuilder(exp)
                    .functions(factorialFunc, rad)
                    .build();

            double result = expression.evaluate();
            tvResult.setText(String.valueOf(result));
            lastAnswer = String.valueOf(result);

        } catch (Exception e) {
            tvResult.setText("Error");
        }
    }

    private void loadInterstitialAd() {
        InterstitialAd.load(this, "ca-app-pub-3940256099942544/1033173712",
                new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        mInterstitialAd = null;
                    }
                });
    }
}
