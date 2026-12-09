package com.percenty.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(12, 17, 31);
    private static final int CARD = Color.rgb(24, 32, 52);
    private static final int INPUT = Color.rgb(33, 43, 67);
    private static final int WHITE = Color.rgb(245, 247, 255);
    private static final int MUTED = Color.rgb(157, 170, 195);
    private static final int PURPLE = Color.rgb(151, 130, 255);
    private static final int MINT = Color.rgb(116, 235, 204);
    private static final String[] MODES = {"Процент", "Увеличить", "Уменьшить", "Доля", "Скидка", "По весу"};
    private static final String[] TITLES = {
            "Процент от числа", "Увеличение на процент", "Уменьшение на процент",
            "Сколько это процентов?", "Расчёт скидки", "Цена по весу"
    };
    private static final String[] DESCRIPTIONS = {
            "Узнайте, сколько составляет процент от числа.",
            "Прибавьте выбранный процент к числу.",
            "Вычтите выбранный процент из числа.",
            "Узнайте, какую долю одно число составляет от другого.",
            "Посчитайте итоговую цену и экономию.",
            "Пересчитайте цену за килограмм, 100 г или 1 г."
    };

    private int mode = 0;
    private int weightBase = 0;
    private final TextView[] modeChips = new TextView[MODES.length];
    private final TextView[] weightChips = new TextView[3];
    private TextView title, description, firstLabel, secondLabel, firstUnit, secondUnit;
    private TextView result, resultCaption, detail, error, exampleTitle;
    private EditText firstInput, secondInput;
    private LinearLayout weightChoice, examples;
    private String clipboardValue = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
        selectMode(0);
    }

    private int dp(float value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable gradient(int first, int second, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{first, second});
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        v.setIncludeFontPadding(false);
        return v;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void addSpace(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        scroll.setClipToPadding(false);
        LinearLayout page = vertical();
        page.setPadding(dp(20), dp(28), dp(20), dp(38));
        scroll.addView(page);
        setContentView(scroll);

        TextView brand = text("✦  ПРОЦЕНТЫ+", 14, MINT, true);
        brand.setLetterSpacing(0.16f);
        page.addView(brand);
        addSpace(page, 12);
        TextView heading = text("Считайте легко.", 31, WHITE, true);
        page.addView(heading);
        addSpace(page, 6);
        TextView sub = text("Проценты, скидки и покупки — в одном месте", 14, MUTED, false);
        page.addView(sub);
        addSpace(page, 26);

        TextView section = text("ВЫБЕРИТЕ РАСЧЁТ", 11, MUTED, true);
        section.setLetterSpacing(0.16f);
        page.addView(section);
        addSpace(page, 12);
        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setClipToPadding(false);
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < MODES.length; i++) {
            final int selected = i;
            TextView chip = text(MODES[i], 14, MUTED, true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(17), 0, dp(17), 0);
            chip.setBackground(shape(CARD, 16));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, dp(42));
            cp.rightMargin = dp(8);
            chipRow.addView(chip, cp);
            chip.setOnClickListener(v -> selectMode(selected));
            modeChips[i] = chip;
        }
        chipScroll.addView(chipRow);
        page.addView(chipScroll);
        addSpace(page, 22);

        LinearLayout form = vertical();
        form.setPadding(dp(20), dp(22), dp(20), dp(22));
        form.setBackground(shape(CARD, 26));
        page.addView(form, new LinearLayout.LayoutParams(-1, -2));

        title = text("", 22, WHITE, true);
        form.addView(title);
        addSpace(form, 7);
        description = text("", 13, MUTED, false);
        description.setLineSpacing(dp(2), 1f);
        form.addView(description);
        addSpace(form, 23);

        firstLabel = text("", 13, MUTED, true);
        form.addView(firstLabel);
        addSpace(form, 9);
        LinearLayout firstBox = inputBox();
        firstInput = makeInput();
        firstUnit = text("", 14, MUTED, true);
        firstBox.addView(firstInput, new LinearLayout.LayoutParams(0, -1, 1));
        firstBox.addView(firstUnit);
        form.addView(firstBox);
        addSpace(form, 18);

        secondLabel = text("", 13, MUTED, true);
        form.addView(secondLabel);
        addSpace(form, 9);
        LinearLayout secondBox = inputBox();
        secondInput = makeInput();
        secondUnit = text("", 14, MUTED, true);
        secondBox.addView(secondInput, new LinearLayout.LayoutParams(0, -1, 1));
        secondBox.addView(secondUnit);
        form.addView(secondBox);

        weightChoice = new LinearLayout(this);
        weightChoice.setOrientation(LinearLayout.HORIZONTAL);
        weightChoice.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.topMargin = dp(18);
        form.addView(weightChoice, wp);
        TextView priceFor = text("Цена указана за", 12, MUTED, false);
        LinearLayout.LayoutParams priceForParams = new LinearLayout.LayoutParams(0, -2, 1);
        weightChoice.addView(priceFor, priceForParams);
        String[] bases = {"1 кг", "100 г", "1 г"};
        for (int i = 0; i < bases.length; i++) {
            final int selected = i;
            TextView chip = text(bases[i], 12, MUTED, true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(10), dp(8), dp(10), dp(8));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, -2);
            cp.leftMargin = dp(5);
            weightChoice.addView(chip, cp);
            chip.setOnClickListener(v -> { weightBase = selected; updateWeightChips(); calculate(); });
            weightChips[i] = chip;
        }

        error = text("", 12, Color.rgb(255, 150, 162), false);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, -2);
        ep.topMargin = dp(13);
        form.addView(error, ep);
        error.setVisibility(View.GONE);

        addSpace(page, 18);
        LinearLayout resultCard = vertical();
        resultCard.setPadding(dp(22), dp(23), dp(22), dp(23));
        resultCard.setBackground(gradient(Color.rgb(64, 51, 112), Color.rgb(31, 94, 106), 26));
        page.addView(resultCard);
        TextView resultTag = text("РЕЗУЛЬТАТ", 11, Color.rgb(197, 217, 239), true);
        resultTag.setLetterSpacing(0.16f);
        resultCard.addView(resultTag);
        addSpace(resultCard, 13);
        result = text("—", 37, WHITE, true);
        resultCard.addView(result);
        addSpace(resultCard, 7);
        resultCaption = text("Введите значения", 14, Color.rgb(215, 226, 238), false);
        resultCard.addView(resultCaption);
        addSpace(resultCard, 13);
        detail = text("", 13, MINT, true);
        resultCard.addView(detail);
        addSpace(resultCard, 20);
        LinearLayout actions = new LinearLayout(this);
        resultCard.addView(actions);
        TextView copy = action("Копировать", true);
        TextView clear = action("Сбросить", false);
        actions.addView(copy, new LinearLayout.LayoutParams(0, dp(42), 1));
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(0, dp(42), 1);
        clearParams.leftMargin = dp(9);
        actions.addView(clear, clearParams);
        copy.setOnClickListener(v -> copyResult());
        clear.setOnClickListener(v -> reset());

        addSpace(page, 25);
        exampleTitle = text("ПОПРОБУЙТЕ ПРИМЕР", 11, MUTED, true);
        exampleTitle.setLetterSpacing(0.16f);
        page.addView(exampleTitle);
        addSpace(page, 12);
        examples = new LinearLayout(this);
        examples.setOrientation(LinearLayout.HORIZONTAL);
        page.addView(examples);
        addSpace(page, 27);
        TextView footer = text("Все расчёты выполняются прямо на устройстве", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        page.addView(footer);
    }

    private LinearLayout inputBox() {
        LinearLayout box = new LinearLayout(this);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(16), 0, dp(16), 0);
        box.setBackground(shape(INPUT, 15));
        box.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(58)));
        return box;
    }

    private EditText makeInput() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(22);
        input.setTextColor(WHITE);
        input.setHintTextColor(Color.rgb(109, 124, 151));
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(0, 0, dp(10), 0);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { calculate(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        return input;
    }

    private TextView action(String label, boolean primary) {
        TextView v = text(label, 13, primary ? BG : WHITE, true);
        v.setGravity(Gravity.CENTER);
        v.setBackground(shape(primary ? MINT : Color.rgb(71, 85, 112), 13));
        return v;
    }

    private void selectMode(int selected) {
        mode = selected;
        for (int i = 0; i < modeChips.length; i++) {
            boolean active = i == mode;
            modeChips[i].setBackground(shape(active ? PURPLE : CARD, 16));
            modeChips[i].setTextColor(active ? BG : MUTED);
        }
        title.setText(TITLES[mode]);
        description.setText(DESCRIPTIONS[mode]);
        String[] firstNames = {"Число", "Исходное число", "Исходное число", "Часть", "Цена до скидки", "Цена"};
        String[] secondNames = {"Процент", "Процент увеличения", "Процент уменьшения", "Целое", "Скидка", "Нужный вес"};
        firstLabel.setText(firstNames[mode]);
        secondLabel.setText(secondNames[mode]);
        firstUnit.setText(mode >= 4 ? "₽" : "");
        secondUnit.setText(mode == 3 ? "" : mode == 5 ? "г" : "%");
        weightChoice.setVisibility(mode == 5 ? View.VISIBLE : View.GONE);
        updateWeightChips();
        firstInput.setHint(mode == 5 ? "Например, 240" : "Например, 1000");
        secondInput.setHint(mode == 5 ? "Например, 200" : mode == 3 ? "Например, 1000" : "Например, 20");
        firstInput.setText("");
        secondInput.setText("");
        populateExamples();
        calculate();
    }

    private void updateWeightChips() {
        for (int i = 0; i < weightChips.length; i++) {
            boolean active = i == weightBase;
            weightChips[i].setBackground(shape(active ? MINT : INPUT, 10));
            weightChips[i].setTextColor(active ? BG : MUTED);
        }
    }

    private void populateExamples() {
        examples.removeAllViews();
        String[][] labels = {
                {"15% от 2 000", "7,5% от 800"}, {"+10% к 1 500", "+25% к 400"},
                {"−15% от 2 000", "−30% от 900"}, {"200 из 1 000", "75 из 300"},
                {"−20% от 1 499 ₽", "−35% от 3 000 ₽"}, {"200 г из 1 кг", "350 г из 1 кг"}
        };
        String[][] a = {{"2000", "800"}, {"1500", "400"}, {"2000", "900"},
                {"200", "75"}, {"1499", "3000"}, {"240", "599"}};
        String[][] b = {{"15", "7,5"}, {"10", "25"}, {"15", "30"},
                {"1000", "300"}, {"20", "35"}, {"200", "350"}};
        for (int i = 0; i < 2; i++) {
            final int example = i;
            TextView chip = text(labels[mode][i], 12, WHITE, true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(10), dp(12), dp(10), dp(12));
            chip.setBackground(shape(CARD, 13));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
            if (i == 1) params.leftMargin = dp(9);
            examples.addView(chip, params);
            chip.setOnClickListener(v -> {
                firstInput.setText(a[mode][example]);
                secondInput.setText(b[mode][example]);
                if (mode == 5) { weightBase = 0; updateWeightChips(); }
                ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(chip.getWindowToken(), 0);
                firstInput.clearFocus();
                secondInput.clearFocus();
                calculate();
            });
        }
    }

    private BigDecimal parse(EditText input) {
        String raw = input.getText().toString().trim().replace(" ", "").replace("\u00a0", "").replace(',', '.');
        if (raw.isEmpty()) return null;
        try {
            BigDecimal value = new BigDecimal(raw);
            if (value.signum() < 0) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Введите корректное неотрицательное число");
        }
    }

    private String format(BigDecimal value, int digits) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(new Locale("ru", "RU"));
        DecimalFormat f = new DecimalFormat("#,##0.####", symbols);
        f.setMinimumFractionDigits(0);
        f.setMaximumFractionDigits(digits);
        f.setRoundingMode(RoundingMode.HALF_UP);
        return f.format(value);
    }

    private void calculate() {
        if (firstInput == null || secondInput == null || result == null) return;
        try {
            BigDecimal a = parse(firstInput);
            BigDecimal b = parse(secondInput);
            if (a == null || b == null) {
                showPending();
                return;
            }
            if ((mode == 2 || mode == 4) && b.compareTo(new BigDecimal("100")) > 0)
                throw new IllegalArgumentException("Процент не может быть больше 100");
            BigDecimal answer;
            String suffix = "";
            String caption;
            String extra = "";
            int digits = 4;
            switch (mode) {
                case 0:
                    answer = Calculator.percentOf(a, b);
                    caption = format(b, 4) + "% от " + format(a, 4);
                    break;
                case 1:
                    answer = Calculator.increase(a, b);
                    caption = "Новое значение";
                    extra = "Прибавлено: +" + format(Calculator.percentOf(a, b), 4);
                    break;
                case 2:
                    answer = Calculator.decrease(a, b);
                    caption = "Новое значение";
                    extra = "Вычтено: −" + format(Calculator.percentOf(a, b), 4);
                    break;
                case 3:
                    answer = Calculator.whatPercent(a, b);
                    suffix = " %";
                    caption = format(a, 4) + " от " + format(b, 4);
                    break;
                case 4:
                    answer = Calculator.decrease(a, b);
                    suffix = " ₽";
                    caption = "Цена со скидкой " + format(b, 4) + "%";
                    extra = "Экономия: " + format(Calculator.percentOf(a, b), 2) + " ₽";
                    digits = 2;
                    break;
                default:
                    BigDecimal base = new BigDecimal(weightBase == 0 ? "1000" : weightBase == 1 ? "100" : "1");
                    answer = Calculator.weightPrice(a, base, b);
                    suffix = " ₽";
                    caption = "Стоимость " + format(b, 4) + " г";
                    extra = "Из цены " + format(a, 2) + " ₽ за " + (weightBase == 0 ? "1 кг" : weightBase == 1 ? "100 г" : "1 г");
                    digits = 2;
            }
            clipboardValue = format(answer, digits) + suffix;
            result.setText(clipboardValue);
            resultCaption.setText(caption);
            detail.setText(extra);
            error.setVisibility(View.GONE);
        } catch (IllegalArgumentException e) {
            showPending();
            error.setText(e.getMessage());
            error.setVisibility(View.VISIBLE);
        }
    }

    private void showPending() {
        clipboardValue = "";
        result.setText("—");
        resultCaption.setText("Введите два значения");
        detail.setText("");
        error.setVisibility(View.GONE);
    }

    private void copyResult() {
        if (clipboardValue.isEmpty()) {
            Toast.makeText(this, "Сначала введите значения", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        manager.setPrimaryClip(ClipData.newPlainText("Результат", clipboardValue));
        Toast.makeText(this, "Результат скопирован", Toast.LENGTH_SHORT).show();
    }

    private void reset() {
        firstInput.setText("");
        secondInput.setText("");
        firstInput.clearFocus();
        secondInput.clearFocus();
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(firstInput.getWindowToken(), 0);
        calculate();
    }
}
