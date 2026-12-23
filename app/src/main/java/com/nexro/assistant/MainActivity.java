package com.nexro.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQ_AUDIO = 10;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private TextView status;
    private boolean ttsReady = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        buildScreen();

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int languageResult = tts.setLanguage(new Locale("fa", "IR"));
                tts.setSpeechRate(0.95f);
                ttsReady = languageResult != TextToSpeech.LANG_MISSING_DATA
                        && languageResult != TextToSpeech.LANG_NOT_SUPPORTED;
                if (ttsReady) say("سلام. من نکسرُو هستم. آماده‌ام.");
                else status.setText("صدای فارسی روی این گوشی در دسترس نیست؛ تنظیمات تبدیل متن به گفتار را بررسی کن.");
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { status.setText("دارم گوش می‌دهم..."); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float v) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() { status.setText("در حال فهمیدن..."); }
                public void onError(int e) { status.setText("صدا دریافت نشد. دوباره تلاش کن."); }
                public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r != null && !r.isEmpty()) handleCommand(r.get(0));
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
        }
    }

    private void buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(28, 40, 28, 40);
        page.setBackgroundColor(0xFF090F1D);

        TextView logo = new TextView(this);
        logo.setText("NEXRO");
        logo.setTextColor(0xFF75B8FF);
        logo.setTextSize(34);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(null, 1);
        page.addView(logo);

        TextView subtitle = new TextView(this);
        subtitle.setText("دستیار هوشمند شخصی تو");
        subtitle.setTextColor(0xFFE6EDF7);
        subtitle.setTextSize(17);
        subtitle.setGravity(Gravity.CENTER);
        page.addView(subtitle);

        status = new TextView(this);
        status.setText("برای شروع، دکمه میکروفون را بزن");
        status.setTextColor(0xFFB7C7DA);
        status.setTextSize(15);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 38, 0, 30);
        page.addView(status);

        Button listen = new Button(this);
        listen.setText("🎙 صحبت با NEXRO");
        listen.setOnClickListener(v -> startListening());
        page.addView(listen);

        Button chrome = new Button(this);
        chrome.setText("باز کردن گوگل کروم");
        chrome.setOnClickListener(v -> openChrome());
        page.addView(chrome);

        Button camera = new Button(this);
        camera.setText("باز کردن دوربین");
        camera.setOnClickListener(v -> openCamera());
        page.addView(camera);

        setContentView(page);
    }

    private void startListening() {
        if (recognizer == null) {
            status.setText("تشخیص گفتار روی این گوشی در دسترس نیست.");
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "با NEXRO فارسی صحبت کن");
        recognizer.startListening(i);
    }

    private void handleCommand(String raw) {
        String q = raw.toLowerCase(Locale.ROOT);
        status.setText("شنیدم: " + raw);
        if (q.contains("کروم") || q.contains("chrome")) {
            say("دارم کروم را باز می‌کنم");
            openChrome();
        } else if (q.contains("دوربین")) {
            say("دوربین را باز می‌کنم");
            openCamera();
        } else if (q.contains("تنظیمات")) {
            say("تنظیمات را باز می‌کنم");
            startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
        } else if (q.contains("جستجو") || q.contains("گوگل")) {
            String search = raw.replace("در گوگل جستجو کن", "").replace("گوگل سرچ کن", "").trim();
            if (search.isEmpty()) search = raw;
            say("نتایج جستجو را باز می‌کنم");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(search))));
        } else {
            say("این دستور هنوز به من آموزش داده نشده. در نسخه بعدی اضافه‌اش می‌کنیم.");
        }
    }

    private void openChrome() {
        Intent launch = getPackageManager().getLaunchIntentForPackage("com.android.chrome");
        if (launch != null) startActivity(launch);
        else startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")));
    }

    private void openCamera() {
        try { startActivity(new Intent("android.media.action.IMAGE_CAPTURE")); }
        catch (Exception e) { Toast.makeText(this, "برنامه دوربین پیدا نشد", Toast.LENGTH_SHORT).show(); }
    }

    private void say(String text) {
        if (ttsReady) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nexro-utterance");
        status.setText(text);
    }

    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
