package com.kumar.language_learning_app;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.graphics.Typeface;
import android.widget.*;
import android.text.InputType;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private LinearLayout content;
    private SharedPreferences prefs;
    private TextToSpeech tts;
    private final ArrayList<Word> words = new ArrayList<>();
    private final HashSet<String> favourites = new HashSet<>();
    private final HashSet<String> learnedToday = new HashSet<>();
    private final ArrayList<Word> quizWords = new ArrayList<>();
    private final ArrayList<String> quizHistory = new ArrayList<>();

    private int currentIndex = 0, quizIndex = 0, quizScore = 0;
    private int points = 0, correctAnswers = 0, wrongAnswers = 0;
    private int dailyGoal = 10, streak = 0, rewardToday = 0;
    private String today, quizLevel = "All";

    private static class Word {
        String english, telugu, level;
        Word(String e, String t, String l) {
            english = e; telugu = t; level = l;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("language_learning_data", MODE_PRIVATE);
        today = dateOf(System.currentTimeMillis());
        loadWords();
        loadStats();
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US);
        });
        showHome();
    }

    private String dateOf(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(millis));
    }

    private void loadWords() {
        String saved = prefs.getString("words", "");
        if (!saved.isEmpty()) {
            try {
                JSONArray array = new JSONArray(saved);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    words.add(new Word(o.getString("english"), o.getString("telugu"),
                            o.optString("level", "Easy")));
                }
            } catch (Exception ignored) { words.clear(); }
        }

        if (words.isEmpty()) {
            String[][] data = {
                {"Apple","ఆపిల్","Easy"},{"Book","పుస్తకం","Easy"},{"Water","నీరు","Easy"},
                {"Food","ఆహారం","Easy"},{"House","ఇల్లు","Easy"},{"School","పాఠశాల","Easy"},
                {"Friend","స్నేహితుడు","Easy"},{"Family","కుటుంబం","Easy"},{"Love","ప్రేమ","Easy"},
                {"Happy","సంతోషంగా","Easy"},{"Sad","బాధగా","Easy"},{"Good","మంచి","Easy"},
                {"Bad","చెడు","Easy"},{"Beautiful","అందమైన","Easy"},{"Big","పెద్ద","Easy"},
                {"Small","చిన్న","Easy"},{"Fast","వేగంగా","Easy"},{"Slow","నెమ్మదిగా","Easy"},
                {"Morning","ఉదయం","Easy"},{"Night","రాత్రి","Easy"},{"Day","రోజు","Easy"},
                {"Time","సమయం","Easy"},{"Work","పని","Easy"},{"Play","ఆడటం","Easy"},
                {"Read","చదవడం","Easy"},{"Write","రాయడం","Easy"},{"Speak","మాట్లాడటం","Easy"},
                {"Listen","వినడం","Easy"},{"Learn","నేర్చుకోవడం","Easy"},{"Teach","బోధించడం","Easy"},
                {"Walk","నడవడం","Easy"},{"Run","పరుగెత్తడం","Easy"},{"Eat","తినడం","Easy"},
                {"Drink","తాగడం","Easy"},{"Sleep","నిద్రపోవడం","Easy"},{"Open","తెరవడం","Easy"},
                {"Close","మూయడం","Easy"},{"Start","ప్రారంభించు","Easy"},{"Stop","ఆపు","Easy"},
                {"Help","సహాయం","Easy"},{"Need","అవసరం","Easy"},{"Want","కావాలి","Easy"},
                {"Come","రావడం","Easy"},{"Go","వెళ్లడం","Easy"},{"Give","ఇవ్వడం","Easy"},
                {"Take","తీసుకోవడం","Easy"},{"Make","తయారు చేయడం","Easy"},{"Buy","కొనడం","Easy"},
                {"Sell","అమ్మడం","Easy"},{"Beautifully","అందంగా","Medium"},
                {"Important","ముఖ్యమైన","Medium"},{"Difficult","కష్టమైన","Medium"},
                {"Possible","సాధ్యమైన","Medium"},{"Improve","మెరుగుపరచు","Medium"},
                {"Understand","అర్థం చేసుకో","Medium"},{"Remember","గుర్తుంచుకో","Medium"},
                {"Forget","మర్చిపోవడం","Medium"},{"Decide","నిర్ణయించు","Medium"},
                {"Choose","ఎంచుకో","Medium"},{"Explain","వివరించు","Medium"},
                {"Prepare","సిద్ధం చేయు","Medium"},{"Practice","సాధన","Medium"},
                {"Knowledge","జ్ఞానం","Medium"},{"Experience","అనుభవం","Medium"},
                {"Success","విజయం","Medium"},{"Failure","వైఫల్యం","Medium"},
                {"Health","ఆరోగ్యం","Medium"},{"Education","విద్య","Medium"},
                {"Environment","పర్యావరణం","Medium"},{"Technology","సాంకేతికత","Medium"},
                {"Opportunity","అవకాశం","Medium"},{"Challenge","సవాలు","Medium"},
                {"Create","సృష్టించు","Medium"},{"Develop","అభివృద్ధి చేయు","Medium"},
                {"Discover","కనుగొను","Medium"},{"Describe","వర్ణించు","Medium"},
                {"Compare","పోల్చు","Medium"},{"Continue","కొనసాగించు","Medium"},
                {"Increase","పెంచు","Medium"},{"Decrease","తగ్గించు","Medium"},
                {"Agree","అంగీకరించు","Medium"},{"Believe","నమ్ము","Medium"},
                {"Achieve","సాధించు","Medium"},{"Allow","అనుమతించు","Medium"},
                {"Avoid","నివారించు","Medium"},{"Require","అవసరపడు","Medium"},
                {"Responsible","బాధ్యతగల","Hard"},{"Determination","దృఢ నిశ్చయం","Hard"},
                {"Communication","సమాచార మార్పిడి","Hard"},{"Confidence","ఆత్మవిశ్వాసం","Hard"},
                {"Consistency","నిరంతరత","Hard"},{"Significant","ప్రాముఖ్యమైన","Hard"},
                {"Consequences","పరిణామాలు","Hard"},{"Persuade","ఒప్పించు","Hard"},
                {"Complicated","సంక్లిష్టమైన","Hard"},{"Achievement","విజయ సాధన","Hard"},
                {"Appreciate","ప్రశంసించు","Hard"},{"Circumstance","పరిస్థితి","Hard"},
                {"Efficient","సమర్థవంతమైన","Hard"},{"Independent","స్వతంత్రమైన","Hard"},
                {"Nevertheless","అయినప్పటికీ","Hard"},{"Reliable","నమ్మదగిన","Hard"},
                {"Essential","అత్యవసరమైన","Hard"},{"Perspective","దృక్కోణం","Hard"},
                {"Sustainable","స్థిరమైన","Hard"},{"Innovative","నూతన ఆవిష్కరణాత్మక","Hard"},
                {"Analyze","విశ్లేషించు","Hard"},{"Evaluate","మూల్యాంకనం చేయు","Hard"},
                {"Implement","అమలు చేయు","Hard"}
            };
            for (String[] row : data) words.add(new Word(row[0], row[1], row[2]));
            saveWords();
        }
        String fav = prefs.getString("favourites", "");
        if (!fav.isEmpty()) favourites.addAll(Arrays.asList(fav.split("\\n")));
    }

    private void saveWords() {
        JSONArray array = new JSONArray();
        try {
            for (Word w : words) {
                JSONObject o = new JSONObject();
                o.put("english", w.english);
                o.put("telugu", w.telugu);
                o.put("level", w.level);
                array.put(o);
            }
            prefs.edit().putString("words", array.toString()).apply();
        } catch (Exception ignored) { }
    }

    private void loadStats() {
        points = prefs.getInt("points", 0);
        correctAnswers = prefs.getInt("correct", 0);
        wrongAnswers = prefs.getInt("wrong", 0);
        dailyGoal = prefs.getInt("goal", 10);
        streak = prefs.getInt("streak", 0);

        String previousDate = prefs.getString("activity_date", "");
        if (!today.equals(previousDate)) {
            String yesterday = dateOf(System.currentTimeMillis() - 86400000L);
            if (!previousDate.isEmpty() && !yesterday.equals(previousDate)) streak = 0;
            learnedToday.clear();
            rewardToday = 0;
            prefs.edit().putString("learned_date", today)
                    .putString("learned_today", "").putInt("reward_today", 0).apply();
        } else {
            rewardToday = prefs.getInt("reward_today", 0);
            String learned = prefs.getString("learned_today", "");
            if (!learned.isEmpty()) learnedToday.addAll(Arrays.asList(learned.split("\\n")));
        }

        String history = prefs.getString("quiz_history", "");
        if (!history.isEmpty()) {
            try {
                JSONArray a = new JSONArray(history);
                for (int i = 0; i < a.length(); i++) quizHistory.add(a.getString(i));
            } catch (Exception ignored) { }
        }
    }

    private void saveStats() {
        JSONArray history = new JSONArray();
        for (String item : quizHistory) history.put(item);
        prefs.edit().putInt("points", points).putInt("correct", correctAnswers)
                .putInt("wrong", wrongAnswers).putInt("goal", dailyGoal)
                .putInt("streak", streak).putInt("reward_today", rewardToday)
                .putString("activity_date", today).putString("learned_date", today)
                .putString("learned_today", joinLines(learnedToday))
                .putString("favourites", joinLines(favourites))
                .putString("quiz_history", history.toString()).apply();
    }

    private String joinLines(Collection<String> values) {
        StringBuilder b = new StringBuilder();
        for (String s : values) {
            if (b.length() > 0) b.append("\n");
            b.append(s.replace("\n", " "));
        }
        return b.toString();
    }

    private void setup(String title) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(18, 18, 18, 18);
        page.setBackgroundColor(0xFFF3F6FA);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(25);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(0xFF17345C);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(8, 12, 8, 18);
        page.addView(heading);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(page);
    }

    private void addText(String text, int size) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(0xFF202B3A);
        v.setPadding(8, 10, 8, 10);
        content.addView(v);
    }

    private void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(16);
        content.addView(b, new LinearLayout.LayoutParams(-1, -2));
        b.setOnClickListener(v -> action.run());
    }

    private void showHome() {
        setup("🌍 Language Learning App");
        addText("English నేర్చుకోండి • తెలుగు అర్థాలు • Daily Practice", 17);
        addText("📚 Words: " + words.size() + "     ⭐ Points: " + points, 17);
        addText("🔥 Streak: " + streak + " days     🎯 Goal: " +
                learnedToday.size() + "/" + dailyGoal, 16);
        button("📖 Learn Vocabulary", this::showLearning);
        button("⭐ Favourite Words", this::showFavourites);
        button("🧠 Random Quiz", this::chooseQuizLevel);
        button("➕ Add New Word", () -> wordDialog(-1));
        button("📝 Manage Words (Edit / Delete)", this::manageWords);
        button("🎯 Daily Goal & Rewards", this::showGoal);
        button("📊 Learning Progress", this::showProgress);
        button("📜 Quiz History", this::showHistory);
    }

    private void showLearning() {
        if (words.isEmpty()) { showHome(); return; }
        currentIndex = Math.max(0, Math.min(currentIndex, words.size() - 1));
        Word w = words.get(currentIndex);
        setup("📖 Learn Vocabulary");
        addText("Word " + (currentIndex + 1) + " / " + words.size() + "     Level: " + w.level, 16);

        TextView en = new TextView(this);
        en.setText(w.english);
        en.setTextSize(34);
        en.setTypeface(null, Typeface.BOLD);
        en.setGravity(Gravity.CENTER);
        en.setTextColor(0xFF123D70);
        en.setPadding(8, 35, 8, 20);
        content.addView(en);

        TextView te = new TextView(this);
        te.setText(w.telugu);
        te.setTextSize(27);
        te.setGravity(Gravity.CENTER);
        te.setTextColor(0xFF16805D);
        te.setPadding(8, 15, 8, 25);
        content.addView(te);

        button("🔊 Hear Pronunciation", () -> {
            if (tts != null) tts.speak(w.english, TextToSpeech.QUEUE_FLUSH, null, "vocab");
        });
        button(favourites.contains(w.english) ? "★ Remove Favourite" : "☆ Add Favourite", () -> {
            if (favourites.contains(w.english)) favourites.remove(w.english);
            else favourites.add(w.english);
            saveStats();
            showLearning();
        });
        button("✓ Mark as Learned (+2 points)", () -> markLearned(w));
        button("⬅ Previous", () -> {
            currentIndex = (currentIndex - 1 + words.size()) % words.size();
            showLearning();
        });
        button("Next ➡", () -> {
            currentIndex = (currentIndex + 1) % words.size();
            showLearning();
        });
        button("Home", this::showHome);
    }

    private void markLearned(Word w) {
        if (!learnedToday.contains(w.english)) {
            learnedToday.add(w.english);
            points += 2;
            if (learnedToday.size() >= dailyGoal && rewardToday == 0) {
                rewardToday = 20;
                points += 20;
                String lastStreakDay = prefs.getString("streak_day", "");
                if (!today.equals(lastStreakDay)) {
                    streak++;
                    prefs.edit().putString("streak_day", today).apply();
                }
                toast("🎉 Daily goal completed! +20 bonus points");
            } else {
                toast("Word learned! +2 points");
            }
            saveStats();
        } else {
            toast("ఈ word ఈరోజు ఇప్పటికే నేర్చుకున్నావు");
        }
        showLearning();
    }

    private void showFavourites() {
        setup("⭐ Favourite Words");
        if (favourites.isEmpty()) addText("No favourite words yet.", 17);
        for (Word w : words) {
            if (favourites.contains(w.english)) {
                button(w.english + " — " + w.telugu, () -> {
                    currentIndex = words.indexOf(w);
                    showLearning();
                });
            }
        }
        button("Home", this::showHome);
    }

    private void manageWords() {
        setup("📝 Manage Vocabulary");
        button("➕ Add New Word", () -> wordDialog(-1));
        for (int i = 0; i < words.size(); i++) {
            final int index = i;
            Word w = words.get(i);
            button(w.english + " — " + w.telugu + " (" + w.level + ")", () -> {
                new AlertDialog.Builder(this).setTitle(w.english)
                        .setItems(new String[]{"Edit Word", "Delete Word", "Cancel"}, (dialog, which) -> {
                            if (which == 0) wordDialog(index);
                            if (which == 1) {
                                new AlertDialog.Builder(this).setMessage("Delete " + w.english + "?")
                                        .setPositiveButton("Delete", (d, x) -> {
                                            favourites.remove(w.english);
                                            words.remove(index);
                                            saveWords();
                                            saveStats();
                                            manageWords();
                                        }).setNegativeButton("Cancel", null).show();
                            }
                        }).show();
            });
        }
        button("Home", this::showHome);
    }

    private void wordDialog(int position) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(24, 8, 24, 0);
        EditText english = new EditText(this);
        english.setHint("English word");
        EditText telugu = new EditText(this);
        telugu.setHint("Telugu meaning");
        Spinner level = new Spinner(this);
        String[] levels = {"Easy", "Medium", "Hard"};
        level.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, levels));
        box.addView(english);
        box.addView(telugu);
        box.addView(level);

        if (position >= 0) {
            Word old = words.get(position);
            english.setText(old.english);
            telugu.setText(old.telugu);
            level.setSelection(Arrays.asList(levels).indexOf(old.level));
        }

        new AlertDialog.Builder(this)
                .setTitle(position < 0 ? "Add New Word" : "Edit Word")
                .setView(box)
                .setPositiveButton("Save", (dialog, which) -> {
                    String e = english.getText().toString().trim();
                    String t = telugu.getText().toString().trim();
                    if (e.isEmpty() || t.isEmpty()) {
                        toast("English word మరియు Telugu meaning రెండూ ఇవ్వండి");
                        return;
                    }
                    for (int i = 0; i < words.size(); i++) {
                        if (i != position && words.get(i).english.equalsIgnoreCase(e)) {
                            toast("ఈ word ఇప్పటికే ఉంది");
                            return;
                        }
                    }
                    if (position < 0) words.add(new Word(e, t, levels[level.getSelectedItemPosition()]));
                    else {
                        Word old = words.get(position);
                        if (!old.english.equals(e)) favourites.remove(old.english);
                        words.set(position, new Word(e, t, levels[level.getSelectedItemPosition()]));
                    }
                    saveWords();
                    saveStats();
                    toast("Word saved successfully");
                    manageWords();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void chooseQuizLevel() {
        new AlertDialog.Builder(this).setTitle("Choose Quiz Level")
                .setItems(new String[]{"Easy", "Medium", "Hard", "All Levels"}, (dialog, which) -> {
                    String[] levels = {"Easy", "Medium", "Hard", "All"};
                    quizLevel = levels[which];
                    startQuiz();
                }).show();
    }

    private void startQuiz() {
        quizWords.clear();
        for (Word w : words) {
            if (quizLevel.equals("All") || w.level.equals(quizLevel)) quizWords.add(w);
        }
        if (quizWords.size() < 4) {
            toast("ఈ level‌లో కనీసం 4 words ఉండాలి");
            return;
        }
        Collections.shuffle(quizWords);
        while (quizWords.size() > 10) quizWords.remove(quizWords.size() - 1);
        quizIndex = 0;
        quizScore = 0;
        showQuizQuestion();
    }

    private void showQuizQuestion() {
        if (quizIndex >= quizWords.size()) {
            finishQuiz();
            return;
        }

        Word question = quizWords.get(quizIndex);
        setup("🧠 Quiz — " + quizLevel);
        addText("Question " + (quizIndex + 1) + " / " + quizWords.size()
                + "       Score: " + quizScore, 17);
        addText("What is the Telugu meaning of:", 18);

        TextView word = new TextView(this);
        word.setText(question.english);
        word.setTextSize(31);
        word.setTypeface(null, Typeface.BOLD);
        word.setGravity(Gravity.CENTER);
        word.setTextColor(0xFF123D70);
        word.setPadding(8, 30, 8, 30);
        content.addView(word);

        ArrayList<String> options = new ArrayList<>();
        options.add(question.telugu);
        ArrayList<Word> otherWords = new ArrayList<>(words);
        otherWords.remove(question);
        Collections.shuffle(otherWords);
        for (Word w : otherWords) {
            if (!options.contains(w.telugu)) options.add(w.telugu);
            if (options.size() == 4) break;
        }
        Collections.shuffle(options);

        for (String option : options) {
            button(option, () -> checkAnswer(question, option));
        }
        button("Cancel Quiz", this::showHome);
    }

    private void checkAnswer(Word question, String selected) {
        if (selected.equals(question.telugu)) {
            quizScore++;
            correctAnswers++;
            points += 5;
            toast("Correct! +5 points");
        } else {
            wrongAnswers++;
            toast("Wrong! Correct answer: " + question.telugu);
        }
        quizIndex++;
        saveStats();
        showQuizQuestion();
    }

    private void finishQuiz() {
        int percent = (int) (quizScore * 100f / quizWords.size());
        lastQuizResult = quizScore + "/" + quizWords.size() + " (" + percent + "%)";
        quizHistory.add(0, dateOf(System.currentTimeMillis()) + " | " + quizLevel
                + " | " + lastQuizResult);
        while (quizHistory.size() > 30) quizHistory.remove(quizHistory.size() - 1);
        saveStats();

        setup("🏆 Quiz Completed");
        addText("Your score: " + lastQuizResult, 24);
        addText("Correct answers: " + quizScore, 18);
        addText("Wrong answers: " + (quizWords.size() - quizScore), 18);
        addText("Total points: " + points, 18);
        button("Play Again", this::chooseQuizLevel);
        button("Home", this::showHome);
    }

    private String lastQuizResult = "Not attempted";

    private void showGoal() {
        setup("🎯 Daily Goal & Rewards");
        addText("Today's learning: " + learnedToday.size() + " / " + dailyGoal, 20);
        addText("Reward earned today: " + rewardToday + " points", 18);
        addText("Current streak: " + streak + " days 🔥", 18);
        addText("Complete your daily goal to earn 20 bonus points.", 17);
        button("Set Daily Goal", () -> {
            EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setHint("Enter goal (1–100)");
            input.setText(String.valueOf(dailyGoal));
            new AlertDialog.Builder(this).setTitle("Daily Learning Goal")
                    .setView(input)
                    .setPositiveButton("Save", (d, w) -> {
                        try {
                            int value = Integer.parseInt(input.getText().toString());
                            if (value < 1 || value > 100) {
                                toast("Goal must be between 1 and 100");
                            } else {
                                dailyGoal = value;
                                saveStats();
                                showGoal();
                            }
                        } catch (Exception e) {
                            toast("Enter a valid number");
                        }
                    }).setNegativeButton("Cancel", null).show();
        });
        button("Home", this::showHome);
    }

    private void showProgress() {
        setup("📊 Learning Progress");
        int learnedAll = prefs.getInt("learned_all", 0);
        int percentage = words.isEmpty() ? 0 : (int) (learnedToday.size() * 100f / dailyGoal);
        if (percentage > 100) percentage = 100;
        addText("Total vocabulary words: " + words.size(), 18);
        addText("Learned today: " + learnedToday.size() + " / " + dailyGoal, 18);
        addText("Today's goal progress: " + percentage + "%", 18);
        addText("Total points: " + points, 18);
        addText("Correct quiz answers: " + correctAnswers, 18);
        addText("Wrong quiz answers: " + wrongAnswers, 18);
        addText("Current daily streak: " + streak + " days", 18);
        addText("Favourite words: " + favourites.size(), 18);
        addText("Quiz attempts: " + quizHistory.size(), 18);
        button("Home", this::showHome);
    }

    private void showHistory() {
        setup("📜 Quiz History");
        if (quizHistory.isEmpty()) addText("No quiz attempts yet. Take a quiz first!", 17);
        for (String item : quizHistory) addText("• " + item, 16);
        button("Clear History", () -> new AlertDialog.Builder(this)
                .setMessage("Clear all quiz history?")
                .setPositiveButton("Clear", (d, w) -> {
                    quizHistory.clear();
                    saveStats();
                    showHistory();
                }).setNegativeButton("Cancel", null).show());
        button("Home", this::showHome);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
