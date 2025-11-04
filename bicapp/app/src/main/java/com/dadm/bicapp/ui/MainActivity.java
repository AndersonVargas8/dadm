package com.dadm.bicapp.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dadm.bicapp.R;

public class MainActivity extends AppCompatActivity {

    private static final String DATA_URL = "https://www.datos.gov.co/resource/te39-v28f.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView linkText = findViewById(R.id.linkDatos);
        Button btnAbrir = findViewById(R.id.btnAbrir);

        // Al hacer clic en el enlace, abrir en el navegador
        linkText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DATA_URL));
            startActivity(intent);
        });

        // Botón para ir al mapa
        btnAbrir.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MapActivity.class);
            startActivity(intent);
        });
    }
}
