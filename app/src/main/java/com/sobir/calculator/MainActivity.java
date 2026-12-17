package com.sobir.calculator;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int BG = Color.parseColor("#121212");
    private static final int BTN_NUMBER = Color.parseColor("#2A2A2E");
    private static final int BTN_FUNC = Color.parseColor("#4A4A52");
    private static final int BTN_OP = Color.parseColor("#FF9F0A");
    private static final int BTN_EQ = Color.parseColor("#30B45A");

    private static final String OPS = "+−×÷";

    private TextView exprView;
    private TextView resultView;
    private String expr = "";
    private boolean justEvaluated = false;
    private String errorMsg = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setFitsSystemWindows(true);
        int pad = dp(12);
        root.setPadding(pad, pad, pad, pad);

        // Дисплей
        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setGravity(Gravity.BOTTOM | Gravity.END);
        display.setPadding(dp(8), 0, dp(8), dp(8));

        exprView = new TextView(this);
        exprView.setTextColor(Color.WHITE);
        exprView.setGravity(Gravity.END | Gravity.BOTTOM);
        exprView.setMaxLines(2);
        exprView.setAutoSizeTextTypeUniformWithConfiguration(
                28, 64, 2, TypedValue.COMPLEX_UNIT_SP);
        exprView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        resultView = new TextView(this);
        resultView.setTextColor(Color.parseColor("#9A9AA2"));
        resultView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        resultView.setGravity(Gravity.END);
        resultView.setMaxLines(1);
        resultView.setPadding(0, dp(6), 0, 0);

        display.addView(exprView);
        display.addView(resultView);
        root.addView(display, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 2f));

        // Кнопки
        String[][] rows = {
                {"C", "⌫", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"±", "0", ".", "="}
        };

        LinearLayout pad4 = new LinearLayout(this);
        pad4.setOrientation(LinearLayout.VERTICAL);
        for (String[] row : rows) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (String label : row) {
                line.addView(makeButton(label), new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            }
            pad4.addView(line, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }
        root.addView(pad4, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 4f));

        setContentView(root);
        refresh();
    }

    private Button makeButton(final String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        b.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        b.setStateListAnimator(null);

        int color;
        if (label.equals("=")) color = BTN_EQ;
        else if (OPS.contains(label)) color = BTN_OP;
        else if (label.equals("C") || label.equals("⌫") || label.equals("%") || label.equals("±"))
            color = BTN_FUNC;
        else color = BTN_NUMBER;

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dp(24));
        shape.setColor(color);
        b.setBackground(shape);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        int m = dp(4);
        lp.setMargins(m, m, m, m);
        b.setLayoutParams(lp);

        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onPress(label);
            }
        });
        return b;
    }

    // ---------- Логика ввода ----------

    private void onPress(String key) {
        errorMsg = null;
        switch (key) {
            case "C":
                expr = "";
                justEvaluated = false;
                break;
            case "⌫":
                if (justEvaluated) {
                    expr = "";
                    justEvaluated = false;
                } else if (!expr.isEmpty()) {
                    expr = expr.substring(0, expr.length() - 1);
                }
                break;
            case "=":
                equalsPressed();
                break;
            case "±":
                toggleSign();
                break;
            case "%":
                if (!expr.isEmpty() && (isDigit(last()) || last() == '%')) {
                    expr += "%";
                    justEvaluated = false;
                }
                break;
            case ".":
                dotPressed();
                break;
            case "+":
            case "−":
            case "×":
            case "÷":
                operatorPressed(key.charAt(0));
                break;
            default:
                digitPressed(key);
        }
        refresh();
    }

    private void digitPressed(String d) {
        if (justEvaluated) {
            expr = "";
            justEvaluated = false;
        }
        if (!expr.isEmpty() && last() == '%') return;
        // Не даём писать 007: если число — это один "0", заменяем его
        int s = lastNumberStart();
        if (s < expr.length() && expr.substring(s).equals("0")) {
            expr = expr.substring(0, s);
        }
        if (expr.length() >= 60) return;
        expr += d;
    }

    private void dotPressed() {
        if (justEvaluated) {
            expr = "";
            justEvaluated = false;
        }
        if (!expr.isEmpty() && last() == '%') return;
        int s = lastNumberStart();
        String current = expr.substring(s);
        if (current.contains(".")) return;
        if (current.isEmpty()) expr += "0";
        expr += ".";
    }

    private void operatorPressed(char op) {
        justEvaluated = false;
        if (expr.isEmpty()) {
            if (op == '−') expr = "−";
            return;
        }
        if (expr.equals("−")) return;
        char l = last();
        if (isOp(l)) {
            // заменяем оператор, но не ломаем унарный минус в начале
            if (expr.length() == 1) return;
            expr = expr.substring(0, expr.length() - 1) + op;
        } else if (l == '.') {
            expr = expr.substring(0, expr.length() - 1) + op;
        } else {
            expr += op;
        }
    }

    private void toggleSign() {
        if (expr.isEmpty()) {
            expr = "−";
            justEvaluated = false;
            return;
        }
        if (!isDigit(last()) && last() != '.' && last() != '%') return;
        justEvaluated = false;
        int s = lastNumberStart();
        boolean hasUnary = s > 0 && expr.charAt(s - 1) == '−'
                && (s - 1 == 0 || isOp(expr.charAt(s - 2)));
        if (hasUnary) {
            expr = expr.substring(0, s - 1) + expr.substring(s);
        } else {
            expr = expr.substring(0, s) + "−" + expr.substring(s);
        }
    }

    private void equalsPressed() {
        String e = stripTrailingOp(expr);
        if (e.isEmpty()) return;
        try {
            double v = Calc.eval(e);
            expr = Calc.format(v).replace('-', '−');
            justEvaluated = true;
        } catch (Calc.CalcException ex) {
            expr = "";
            justEvaluated = false;
            errorMsg = ex.getMessage();
        }
    }

    // ---------- Вспомогательное ----------

    private void refresh() {
        exprView.setText(expr);
        if (errorMsg != null) {
            resultView.setTextColor(Color.parseColor("#FF5A5F"));
            resultView.setText(errorMsg);
            return;
        }
        resultView.setTextColor(Color.parseColor("#9A9AA2"));
        String e = stripTrailingOp(expr);
        boolean hasOperation = false;
        for (int i = 1; i < e.length(); i++) {
            char c = e.charAt(i);
            if (isOp(c) || c == '%') {
                hasOperation = true;
                break;
            }
        }
        if (hasOperation && !justEvaluated) {
            try {
                resultView.setText("= " + Calc.format(Calc.eval(e)).replace('-', '−'));
            } catch (Calc.CalcException ex) {
                resultView.setText("");
            }
        } else {
            resultView.setText("");
        }
    }

    private String stripTrailingOp(String e) {
        while (!e.isEmpty() && (isOp(e.charAt(e.length() - 1)) || e.charAt(e.length() - 1) == '.')) {
            e = e.substring(0, e.length() - 1);
        }
        return e;
    }

    /** Индекс начала последнего числа в выражении (после последнего оператора). */
    private int lastNumberStart() {
        int i = expr.length();
        while (i > 0) {
            char c = expr.charAt(i - 1);
            if (isDigit(c) || c == '.') i--;
            else break;
        }
        return i;
    }

    private char last() {
        return expr.charAt(expr.length() - 1);
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isOp(char c) {
        return OPS.indexOf(c) >= 0;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }
}
