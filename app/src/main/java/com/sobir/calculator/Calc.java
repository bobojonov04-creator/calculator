package com.sobir.calculator;

import java.math.BigDecimal;
import java.math.MathContext;

/** Разбор и вычисление выражений: + − × ÷ % и унарный минус. Без зависимостей от Android. */
public class Calc {

    public static class CalcException extends Exception {
        public CalcException(String message) {
            super(message);
        }
    }

    private final String s;
    private int pos = 0;
    private boolean termIsPercent = false;

    private Calc(String s) {
        this.s = s;
    }

    public static double eval(String expression) throws CalcException {
        Calc c = new Calc(expression);
        double v = c.parseExpr();
        if (c.pos != c.s.length()) throw new CalcException("Лишние символы");
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new CalcException("Ошибка");
        return v;
    }

    /** Красивый вывод: до 12 значащих цифр, без хвоста нулей. */
    public static String format(double v) {
        if (v == 0) return "0";
        BigDecimal bd = new BigDecimal(v).round(new MathContext(12)).stripTrailingZeros();
        String out = bd.toPlainString();
        if (out.length() > 18) {
            out = bd.toEngineeringString();
        }
        return out;
    }

    private double parseExpr() throws CalcException {
        double left = parseTerm();
        while (pos < s.length()) {
            char op = s.charAt(pos);
            if (op != '+' && op != '−') break;
            pos++;
            double right = parseTerm();
            // 200 + 10% = 220 (процент от левой части)
            if (termIsPercent) right = left * right;
            left = (op == '+') ? left + right : left - right;
        }
        return left;
    }

    private double parseTerm() throws CalcException {
        int startPos = pos;
        double left = parseUnary();
        boolean single = true;
        while (pos < s.length()) {
            char op = s.charAt(pos);
            if (op != '×' && op != '÷') break;
            single = false;
            pos++;
            double right = parseUnary();
            if (op == '×') {
                left = left * right;
            } else {
                if (right == 0) throw new CalcException("Деление на ноль");
                left = left / right;
            }
        }
        if (!single) termIsPercent = false;
        return left;
    }

    private double parseUnary() throws CalcException {
        if (pos < s.length()) {
            char c = s.charAt(pos);
            if (c == '−') {
                pos++;
                return -parseUnary();
            }
            if (c == '+') {
                pos++;
                return parseUnary();
            }
        }
        return parsePostfix();
    }

    private double parsePostfix() throws CalcException {
        double v = parseNumber();
        boolean pct = false;
        while (pos < s.length() && s.charAt(pos) == '%') {
            pos++;
            v = v / 100.0;
            pct = true;
        }
        termIsPercent = pct;
        return v;
    }

    private double parseNumber() throws CalcException {
        int start = pos;
        while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
            pos++;
        }
        if (start == pos) throw new CalcException("Ожидалось число");
        try {
            return Double.parseDouble(s.substring(start, pos));
        } catch (NumberFormatException e) {
            throw new CalcException("Неверное число");
        }
    }
}
