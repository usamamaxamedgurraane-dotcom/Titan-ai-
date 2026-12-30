package com.titanai.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int GREEN = Color.rgb(19, 126, 70);
    private static final int DARK_GREEN = Color.rgb(13, 75, 47);
    private static final int PALE_GREEN = Color.rgb(236, 247, 239);
    private static final int TEXT = Color.rgb(29, 42, 34);
    private static final int MUTED = Color.rgb(105, 119, 110);
    private static final String[] NAV_ITEMS = {
            "Executive", "Agents", "Finance", "Language", "Governance"
    };
    private static final String[] LANGUAGES = {
            "Somali — Soomaali", "English", "Arabic — العربية",
            "French — Français", "Swahili — Kiswahili", "Spanish — Español"
    };

    private LinearLayout appRoot;
    private LinearLayout page;
    private String currentScreen = "Executive";
    private LocalStore localStore;
    private SecureKeyStore secureKeyStore;
    private GeminiClient geminiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        localStore = new LocalStore(this);
        secureKeyStore = new SecureKeyStore(this);
        geminiClient = new GeminiClient();
        getWindow().setStatusBarColor(Color.rgb(245, 249, 246));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        showScreen(currentScreen);
    }

    private void showScreen(String name) {
        currentScreen = name;
        appRoot = new LinearLayout(this);
        appRoot.setOrientation(LinearLayout.VERTICAL);
        appRoot.setBackgroundColor(Color.rgb(247, 250, 248));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20), dp(12), dp(20), dp(12));
        top.setBackgroundColor(Color.WHITE);
        TextView brand = text("TITAN", 21, DARK_GREEN, true);
        TextView ai = text(" AI", 21, GREEN, true);
        LinearLayout brandLine = new LinearLayout(this);
        brandLine.addView(brand);
        brandLine.addView(ai);
        top.addView(brandLine, new LinearLayout.LayoutParams(0, dp(36), 1));
        TextView status = text(secureKeyStore.hasKey() ? "●  AI READY" : "●  LOCAL MODE", 11,
                secureKeyStore.hasKey() ? GREEN : MUTED, true);
        top.addView(status);
        appRoot.addView(top);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(20));
        scroll.addView(page);
        appRoot.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        appRoot.addView(buildNavigation());
        setContentView(appRoot);
        switch (name) {
            case "Agents": buildAgents(); break;
            case "Finance": buildFinance(); break;
            case "Language": buildLanguage(); break;
            case "Governance": buildGovernance(); break;
            default: buildExecutive();
        }
    }

    private View buildNavigation() {
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(Color.WHITE);
        nav.setElevation(dp(8));
        nav.setPadding(dp(3), dp(5), dp(3), dp(5));
        for (String item : NAV_ITEMS) {
            final String destination = item;
            TextView tab = text(item, 10, currentScreen.equals(item) ? GREEN : MUTED, currentScreen.equals(item));
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(2), dp(10), dp(2), dp(10));
            tab.setMinHeight(dp(44));
            tab.setOnClickListener(v -> showScreen(destination));
            nav.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return nav;
    }

    private void buildExecutive() {
        page.addView(text("Good morning", 14, MUTED, false));
        page.addView(text("Executive intelligence", 27, TEXT, true));
        page.addView(gap(16));
        LinearLayout hero = card(DARK_GREEN);
        hero.addView(text("YOUR STRATEGIC COPILOT", 11, Color.rgb(176, 223, 190), true));
        hero.addView(text("See the signal.\nMake the next move.", 25, Color.WHITE, true),
                marginParams(-1, -2, 0, 10, 0, 8));
        hero.addView(text("Turn organizational context into clear, actionable decisions.", 14,
                Color.rgb(222, 239, 226), false));
        Button briefing = button("Generate executive briefing", true);
        briefing.setOnClickListener(v -> {
            TextView output = newOutputCard();
            runGemini("Act as a concise executive intelligence advisor. Give a practical leadership briefing with: 3 key signals, 2 risks, and 3 prioritized actions. Clearly label assumptions. Organization context: " +
                    "Prepare a general briefing for a business leader; ask for missing context only if necessary.", output, briefing);
        });
        hero.addView(briefing, marginParams(-1, dp(48), 0, 16, 0, 0));
        page.addView(hero);

        page.addView(sectionTitle("Your intelligence suite"));
        page.addView(moduleCard("Specialized AI agents", "Strategy, risk, operations and people", "Agents"));
        page.addView(moduleCard("Finance & forecasting", "Model growth and save local scenarios", "Finance"));
        page.addView(moduleCard("Global communication", "Translate across six supported languages", "Language"));
        page.addView(moduleCard("Security & governance", "Manage your Gemini key and local data", "Governance"));
        page.addView(gap(8));
        page.addView(text("Privacy-first by design", 16, TEXT, true));
        page.addView(text("Your finance scenarios stay on this device. AI requests are sent to Google Gemini only when you choose an AI action.", 13, MUTED, false),
                marginParams(-1, -2, 0, 5, 0, 4));
    }

    private void buildAgents() {
        page.addView(text("SPECIALIZED AI AGENTS", 11, GREEN, true));
        page.addView(text("Expertise on demand", 27, TEXT, true));
        page.addView(text("Choose a focused agent to turn a business question into a practical next step.", 14, MUTED, false),
                marginParams(-1, -2, 0, 7, 0, 15));
        EditText context = input("Add your question or organization context (optional)", false);
        context.setMinLines(3);
        context.setGravity(Gravity.TOP | Gravity.START);
        page.addView(context, marginParams(-1, -2, 0, 0, 0, 14));
        String[][] agents = {
                {"Strategy advisor", "Priorities, market position and growth", "Build a concise strategy brief: clarify the objective, assess options and trade-offs, recommend a prioritized plan, and define measurable success indicators."},
                {"Risk analyst", "Risks, controls and resilience", "Identify the most important business risks, rate likelihood and impact qualitatively, and recommend proportionate mitigations and early-warning indicators. Do not claim certainty."},
                {"Operations optimizer", "Processes, execution and efficiency", "Analyze the operational challenge, identify likely bottlenecks, propose a practical improvement plan, and suggest measurable process indicators."},
                {"People partner", "Team health and leadership", "Offer thoughtful, inclusive people and leadership guidance. Identify considerations, practical next steps, and fair ways to evaluate outcomes."}
        };
        for (String[] agent : agents) {
            LinearLayout item = card(Color.WHITE);
            item.addView(text(agent[0], 17, TEXT, true));
            item.addView(text(agent[1], 13, MUTED, false), marginParams(-1, -2, 0, 2, 0, 10));
            Button action = button("Ask this agent", false);
            action.setOnClickListener(v -> runGemini(agent[2] + "\n\nContext: " + context.getText().toString().trim(),
                    newOutputCard(), action));
            item.addView(action, marginParams(-1, dp(44), 0, 0, 0, 0));
            page.addView(item);
        }
    }

    private void buildFinance() {
        page.addView(text("FINANCE & FORECASTING", 11, GREEN, true));
        page.addView(text("Model your next move", 27, TEXT, true));
        page.addView(text("A simple 12-month projection, calculated on your device.", 14, MUTED, false),
                marginParams(-1, -2, 0, 3, 0, 16));
        EditText revenue = input("Current annual revenue", false);
        revenue.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText costs = input("Current annual operating costs", false);
        costs.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText growth = input("Expected revenue growth (%)", false);
        growth.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        page.addView(labeledInput("Annual revenue", revenue));
        page.addView(labeledInput("Annual costs", costs));
        page.addView(labeledInput("Revenue growth", growth));
        Button calculate = button("Calculate and save forecast", true);
        TextView result = new TextView(this);
        calculate.setOnClickListener(v -> {
            try {
                double currentRevenue = parseNumber(revenue.getText().toString());
                double currentCosts = parseNumber(costs.getText().toString());
                double growthRate = parseNumber(growth.getText().toString());
                if (currentRevenue < 0 || currentCosts < 0 || growthRate < -100 || growthRate > 1000) {
                    throw new IllegalArgumentException("Use non-negative amounts and a growth rate from -100% to 1000%.");
                }
                double projectedRevenue = currentRevenue * (1 + growthRate / 100);
                double projectedProfit = projectedRevenue - currentCosts;
                localStore.saveForecast(currentRevenue, currentCosts, growthRate, projectedProfit);
                result.setText("12-month outlook\nProjected revenue  " + money(projectedRevenue) +
                        "\nProjected operating profit  " + money(projectedProfit));
                result.setVisibility(View.VISIBLE);
                page.removeView(findHistoryView());
                page.addView(buildHistory(), page.getChildCount());
            } catch (IllegalArgumentException error) {
                Toast.makeText(this, error.getMessage() == null ? "Enter valid numbers." : error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
        page.addView(calculate, marginParams(-1, dp(50), 0, 7, 0, 12));
        result.setTextColor(DARK_GREEN);
        result.setTextSize(15);
        result.setTypeface(null, Typeface.BOLD);
        result.setPadding(dp(15), dp(14), dp(15), dp(14));
        result.setBackground(shape(PALE_GREEN, 14));
        result.setVisibility(View.GONE);
        page.addView(result, marginParams(-1, -2, 0, 0, 0, 12));
        page.addView(buildHistory());
        page.addView(text("Projection formula: revenue × (1 + growth rate) − current annual costs. This is a planning estimate, not financial advice.", 12, MUTED, false),
                marginParams(-1, -2, 0, 8, 0, 0));
    }

    private View findHistoryView() {
        if (page == null) return new View(this);
        for (int i = 0; i < page.getChildCount(); i++) {
            View child = page.getChildAt(i);
            if (child.getTag() != null && "history".equals(child.getTag())) return child;
        }
        return new View(this);
    }

    private View buildHistory() {
        LinearLayout history = new LinearLayout(this);
        history.setTag("history");
        history.setOrientation(LinearLayout.VERTICAL);
        history.addView(text("Saved on this device", 16, TEXT, true));
        List<String> rows = localStore.recentForecasts();
        if (rows.isEmpty()) {
            history.addView(text("Your saved forecasts will appear here.", 13, MUTED, false),
                    marginParams(-1, -2, 0, 3, 0, 0));
            return history;
        }
        for (String row : rows) {
            String[] values = row.split("\\|");
            long createdAt = Long.parseLong(values[0]);
            String date = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(createdAt));
            history.addView(text(date + "  ·  Revenue " + money(Double.parseDouble(values[1])) +
                    "  ·  Forecast profit " + money(Double.parseDouble(values[2])), 13, MUTED, false),
                    marginParams(-1, -2, 0, 6, 0, 0));
        }
        return history;
    }

    private void buildLanguage() {
        page.addView(text("GLOBAL COMMUNICATION", 11, GREEN, true));
        page.addView(text("Speak across borders", 27, TEXT, true));
        page.addView(text("Translate with Gemini while keeping the original text in the editor.", 14, MUTED, false),
                marginParams(-1, -2, 0, 4, 0, 15));
        page.addView(text("Translate into", 13, TEXT, true), marginParams(-1, -2, 0, 0, 0, 5));
        Spinner language = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, LANGUAGES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        language.setAdapter(adapter);
        language.setSelection(1);
        page.addView(language, marginParams(-1, dp(48), 0, 0, 0, 12));

        EditText source = input("Type or paste text to translate", false);
        source.setMinLines(5);
        source.setGravity(Gravity.TOP | Gravity.START);
        page.addView(source, marginParams(-1, -2, 0, 0, 0, 12));
        Button translate = button("Translate with Gemini", true);
        translate.setOnClickListener(v -> {
            String content = source.getText().toString().trim();
            if (content.isEmpty()) {
                Toast.makeText(this, "Enter text to translate.", Toast.LENGTH_SHORT).show();
                return;
            }
            String selected = LANGUAGES[language.getSelectedItemPosition()];
            runGemini("Translate the following text into " + selected +
                    ". Preserve its meaning and tone. Return only the translation.\n\nText:\n" + content,
                    newOutputCard(), translate);
        });
        page.addView(translate, marginParams(-1, dp(50), 0, 0, 0, 16));
        page.addView(text("Somali  ·  English  ·  Arabic  ·  French  ·  Swahili  ·  Spanish", 12, MUTED, false));
    }

    private void buildGovernance() {
        page.addView(text("SECURITY & GOVERNANCE", 11, GREEN, true));
        page.addView(text("Your controls, in one place", 27, TEXT, true));
        page.addView(text("Connect Gemini with your own API key. It is encrypted on-device with Android Keystore.", 14, MUTED, false),
                marginParams(-1, -2, 0, 3, 0, 15));

        LinearLayout securityCard = card(Color.WHITE);
        securityCard.addView(text("Gemini API connection", 17, TEXT, true));
        securityCard.addView(text(secureKeyStore.hasKey() ? "API key stored securely on this device." :
                "No API key saved. AI actions need a Google Gemini API key.", 13, MUTED, false),
                marginParams(-1, -2, 0, 3, 0, 10));
        EditText keyInput = input("Paste Gemini API key", true);
        securityCard.addView(keyInput, marginParams(-1, dp(50), 0, 0, 0, 9));
        Button save = button("Save encrypted key", true);
        save.setOnClickListener(v -> {
            String value = keyInput.getText().toString().trim();
            if (value.isEmpty()) {
                Toast.makeText(this, "Paste an API key first.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                secureKeyStore.save(value);
                keyInput.setText("");
                Toast.makeText(this, "API key encrypted and saved on this device.", Toast.LENGTH_LONG).show();
                showScreen("Governance");
            } catch (Exception error) {
                Toast.makeText(this, "Could not securely save the API key.", Toast.LENGTH_LONG).show();
            }
        });
        securityCard.addView(save, marginParams(-1, dp(46), 0, 0, 0, 6));
        Button remove = button("Remove saved API key", false);
        remove.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Remove API key?")
                .setMessage("AI features will be unavailable until you save a key again.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (dialog, which) -> {
                    try {
                        secureKeyStore.clear();
                        showScreen("Governance");
                    } catch (Exception error) {
                        Toast.makeText(this, "Could not remove the saved API key.", Toast.LENGTH_LONG).show();
                    }
                }).show());
        securityCard.addView(remove, marginParams(-1, dp(44), 0, 0, 0, 0));
        page.addView(securityCard);

        LinearLayout dataCard = card(Color.WHITE);
        dataCard.addView(text("Local data", 17, TEXT, true));
        dataCard.addView(text(localStore.forecastCount() + " finance forecast(s) stored in the app's private database.", 13, MUTED, false),
                marginParams(-1, -2, 0, 3, 0, 10));
        Button clear = button("Clear local forecasts", false);
        clear.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Clear local forecasts?")
                .setMessage("This permanently removes all saved forecast records from this device.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (dialog, which) -> {
                    localStore.clearForecasts();
                    Toast.makeText(this, "Local forecasts cleared.", Toast.LENGTH_SHORT).show();
                    showScreen("Governance");
                }).show());
        dataCard.addView(clear, marginParams(-1, dp(44), 0, 0, 0, 0));
        page.addView(dataCard);

        page.addView(text("Data handling", 16, TEXT, true));
        page.addView(text("Forecast inputs and saved scenarios remain in the app's private SQLite database. AI prompts and responses are sent over HTTPS to Google Gemini when you run an AI action. Your API key is sent in the request header and encrypted at rest using an Android Keystore key.", 13, MUTED, false),
                marginParams(-1, -2, 0, 5, 0, 8));
    }

    private void runGemini(String prompt, TextView output, Button action) {
        final String apiKey;
        try {
            apiKey = secureKeyStore.read();
        } catch (Exception error) {
            output.setText("The saved API key could not be decrypted. Remove it and save the key again.");
            return;
        }
        if (apiKey.isEmpty()) {
            output.setText("Set up your Gemini API key in Security & Governance to use AI features.");
            return;
        }
        action.setEnabled(false);
        action.setText("Thinking…");
        output.setText("Connecting securely to Gemini…");
        geminiClient.generate(apiKey, prompt, (answer, error) -> {
            action.setEnabled(true);
            action.setText(actionLabel(action));
            if (error != null) {
                output.setText("Unable to complete the request. " +
                        (error.getMessage() == null ? "Check your connection and API key." : error.getMessage()));
            } else {
                output.setText(answer);
            }
        });
    }

    private String actionLabel(Button action) {
        Object label = action.getTag();
        return label instanceof String ? (String) label : "Try again";
    }

    private TextView newOutputCard() {
        LinearLayout outputCard = card(Color.WHITE);
        TextView output = text("AI response will appear here.", 14, TEXT, false);
        output.setTextIsSelectable(true);
        outputCard.addView(output);
        page.addView(outputCard);
        outputCard.setTag(output);
        return output;
    }

    private LinearLayout moduleCard(String title, String subtitle, String destination) {
        LinearLayout item = card(Color.WHITE);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.addView(text(title, 15, TEXT, true));
        copy.addView(text(subtitle, 12, MUTED, false), marginParams(-1, -2, 0, 2, 0, 0));
        item.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        TextView arrow = text("›", 28, GREEN, true);
        item.addView(arrow);
        item.setOnClickListener(v -> showScreen(destination));
        return item;
    }

    private LinearLayout labeledInput(String label, EditText field) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.addView(text(label, 13, TEXT, true), marginParams(-1, -2, 0, 0, 0, 5));
        block.addView(field, new LinearLayout.LayoutParams(-1, dp(50)));
        block.setPadding(0, 0, 0, dp(11));
        return block;
    }

    private EditText input(String hint, boolean secret) {
        EditText field = new EditText(this);
        field.setSingleLine(!hint.contains("context") && !hint.contains("translate"));
        field.setHint(hint);
        field.setTextSize(14);
        field.setTextColor(TEXT);
        field.setHintTextColor(MUTED);
        field.setPadding(dp(13), dp(9), dp(13), dp(9));
        field.setBackground(shape(Color.WHITE, 10));
        field.setElevation(dp(1));
        if (secret) field.setTransformationMethod(PasswordTransformationMethod.getInstance());
        return field;
    }

    private LinearLayout card(int backgroundColor) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(15), dp(14), dp(15), dp(14));
        box.setBackground(shape(backgroundColor, 16));
        box.setElevation(dp(1));
        LinearLayout.LayoutParams params = marginParams(-1, -2, 0, 0, 0, 12);
        box.setLayoutParams(params);
        return box;
    }

    private TextView sectionTitle(String value) {
        return text(value, 16, TEXT, true);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, Typeface.BOLD);
        view.setLineSpacing(dp(2), 1f);
        return view;
    }

    private Button button(String label, boolean primary) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextColor(primary ? Color.WHITE : GREEN);
        button.setBackground(shape(primary ? GREEN : PALE_GREEN, 11));
        button.setMinHeight(dp(44));
        button.setPadding(dp(10), 0, dp(10), 0);
        button.setTag(label);
        return button;
    }

    private View gap(int height) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(height)));
        return view;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private LinearLayout.LayoutParams marginParams(int width, int height,
                                                   int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private double parseNumber(String value) {
        if (value.trim().isEmpty()) throw new NumberFormatException("Enter a value in all fields.");
        return Double.parseDouble(value.trim());
    }

    private String money(double value) {
        return NumberFormat.getCurrencyInstance(Locale.getDefault()).format(value);
    }
}
