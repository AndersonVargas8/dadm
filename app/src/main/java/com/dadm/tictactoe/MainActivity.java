package com.dadm.tictactoe;

import android.app.Dialog;
import android.content.DialogInterface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private TicTacToeGame mGame;
    private BoardView mBoardView;
    private TextView mInfoTextView;
    private TextView mScoreTextView;
    private boolean mGameOver = false;

    // Sonidos
    private MediaPlayer mHumanMediaPlayer;
    private MediaPlayer mComputerMediaPlayer;

    // Firebase
    private DatabaseReference mGameRef;
    private String mGameId;
    private String mPlayer; // "X" o "O"

    private final Handler mHandler = new Handler();

    // Listener táctil
    private final View.OnTouchListener mTouchListener = new View.OnTouchListener() {
        public boolean onTouch(View v, MotionEvent event) {
            if (mGameOver) return false;

            int col = (int) event.getX() / mBoardView.getBoardCellWidth();
            int row = (int) event.getY() / mBoardView.getBoardCellHeight();
            int pos = row * 3 + col;

            if (setMove(mPlayer.charAt(0), pos)) {
                int winner = mGame.checkForWinner();
                if (winner != 0) checkWinner(winner);
            }

            return false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicialización de vistas
        mInfoTextView = findViewById(R.id.information);
        mScoreTextView = findViewById(R.id.scores);
        mBoardView = findViewById(R.id.board);

        mGame = new TicTacToeGame();
        mBoardView.setGame(mGame);
        mBoardView.setOnTouchListener(mTouchListener);

        // Recuperar datos del intent
        mGameId = getIntent().getStringExtra("gameId");
        mPlayer = getIntent().getStringExtra("player");

        // Conectar con Firebase
        mGameRef = FirebaseDatabase.getInstance().getReference("games").child(mGameId);

        // Escuchar cambios en la partida
        mGameRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String boardStr = snapshot.child("board").getValue(String.class);
                    String turn = snapshot.child("turn").getValue(String.class);
                    String status = snapshot.child("status").getValue(String.class);

                    if (boardStr != null) {
                        mGame.setBoardState(boardStr.toCharArray());
                        mBoardView.invalidate();
                    }

                    if (status != null && status.equals("finished")) {
                        mInfoTextView.setText("Partida finalizada.");
                        mGameOver = true;
                        return;
                    }

                    if (turn != null) {
                        if (turn.equals(mPlayer)) {
                            mInfoTextView.setText("Tu turno.");
                            mGameOver = false;
                        } else {
                            mInfoTextView.setText("Esperando al otro jugador...");
                            mGameOver = true;
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        startNewGame();
    }

    /** Inicia un nuevo juego */
    private void startNewGame() {
        mGame.clearBoard();
        mGameOver = false;
        mBoardView.invalidate();
        mInfoTextView.setText("Esperando al otro jugador...");
    }

    /** Coloca una jugada y sincroniza con Firebase */
    private boolean setMove(char player, int location) {
        if (mGame.setMove(player, location)) {
            mBoardView.invalidate();

            // Actualizar tablero en Firebase
            String nextTurn = (player == 'X') ? "O" : "X";
            mGameRef.child("board").setValue(new String(mGame.getBoardState()));
            mGameRef.child("turn").setValue(String.valueOf(nextTurn));

            // Reproducir sonido
            if (player == 'X') mHumanMediaPlayer.start();
            else mComputerMediaPlayer.start();

            return true;
        }
        return false;
    }

    /** Revisa si hay ganador */
    private void checkWinner(int winner) {
        if (winner == 1) {
            mInfoTextView.setText("¡Empate!");
            mGameRef.child("status").setValue("finished");
            mGameOver = true;
        } else if (winner == 2) {
            mInfoTextView.setText("Ganó X");
            mGameRef.child("status").setValue("finished");
            mGameOver = true;
        } else if (winner == 3) {
            mInfoTextView.setText("Ganó O");
            mGameRef.child("status").setValue("finished");
            mGameOver = true;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.new_game) {
            startNewGame();
            return true;
        } else if (id == R.id.quit) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mHumanMediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.move_human);
        mComputerMediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.move_android);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mHumanMediaPlayer != null) mHumanMediaPlayer.release();
        if (mComputerMediaPlayer != null) mComputerMediaPlayer.release();
    }
}
