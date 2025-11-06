package com.example.bicapp.ui;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bicapp.R;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ChatActivity extends AppCompatActivity {

    private EditText inputText;
    private Button sendButton;
    private TextView chatOutput;

    private static final String API_KEY = "AIzaSyCI-xH5ILHkav4W13v54vHOtHg6DUkxz-g";
    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        inputText = findViewById(R.id.inputText);
        sendButton = findViewById(R.id.sendButton);
        chatOutput = findViewById(R.id.chatOutput);

        sendButton.setOnClickListener(v -> {
            String userInput = inputText.getText().toString().trim();
            if (!userInput.isEmpty()) {
                appendChat("🧍‍♂️ Tú: " + userInput);
                new AskGemini().execute(userInput);
                inputText.setText("");
            } else {
                appendChat("⚠️ Escribe algo antes de enviar.");
            }
        });
    }

    private void appendChat(String message) {
        chatOutput.append("\n" + message + "\n");
    }

    private class AskGemini extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... prompts) {
            try {
                String prompt = prompts[0];
                URL url = new URL(API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("X-goog-api-key", API_KEY);
                conn.setDoOutput(true);

                // cuerpo JSON
                String jsonInputString =
                        "{ \"contents\": [ { \"parts\": [ { \"text\": \"" + prompt.replace("\"", "\\\"") + "\" } ] } ] }";
                conn.getOutputStream().write(jsonInputString.getBytes("UTF-8"));

                // leer la respuesta
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();

                // parsear JSON
                JSONObject jsonResponse = new JSONObject(response.toString());
                return jsonResponse
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");

            } catch (Exception e) {
                e.printStackTrace();
                return "❌ Error al conectar con Gemini: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            appendChat("🤖 Gemini: " + result);
        }
    }
}
