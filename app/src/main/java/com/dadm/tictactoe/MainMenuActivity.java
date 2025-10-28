package com.dadm.tictactoe;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MainMenuActivity extends AppCompatActivity {

    private Button btnCreateGame;
    private ListView gamesList;

    private DatabaseReference mGamesRef;
    private ArrayAdapter<String> mAdapter;
    private ArrayList<String> mGameIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_menu_activity);

        btnCreateGame = findViewById(R.id.btnCreateGame);
        gamesList = findViewById(R.id.gamesList);

        // Firebase: referencia a /games
        mGamesRef = FirebaseDatabase.getInstance().getReference("games");

        // Adaptador para mostrar partidas
        mAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, mGameIds);
        gamesList.setAdapter(mAdapter);

        // Escuchar cambios en Firebase
        mGamesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mGameIds.clear();
                for (DataSnapshot gameSnapshot : snapshot.getChildren()) {
                    String gameId = gameSnapshot.getKey();
                    String status = gameSnapshot.child("status").getValue(String.class);
                    if (status != null && status.equals("waiting")) {
                        mGameIds.add(gameId);
                    }
                }
                mAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainMenuActivity.this, "Error al cargar partidas", Toast.LENGTH_SHORT).show();
            }
        });

        // Crear nueva partida
        btnCreateGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String gameId = UUID.randomUUID().toString();

                Map<String, Object> gameData = new HashMap<>();
                gameData.put("board", "         "); // 9 espacios vacíos
                gameData.put("turn", "X");
                gameData.put("status", "waiting");

                mGamesRef.child(gameId).setValue(gameData)
                        .addOnSuccessListener(unused -> {
                            Intent intent = new Intent(MainMenuActivity.this, MainActivity.class);
                            intent.putExtra("gameId", gameId);
                            intent.putExtra("player", "X"); // jugador que crea la partida
                            startActivity(intent);
                        });
            }
        });

        // Unirse a una partida
        gamesList.setOnItemClickListener((parent, view, position, id) -> {
            String gameId = mGameIds.get(position);

            mGamesRef.child(gameId).child("status").setValue("playing");
            Intent intent = new Intent(MainMenuActivity.this, MainActivity.class);
            intent.putExtra("gameId", gameId);
            intent.putExtra("player", "O"); // jugador que se une
            startActivity(intent);
        });
    }
}
