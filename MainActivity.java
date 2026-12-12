package com.example.hospitalescape;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvHealth, tvRoom, tvRoomScene, tvObjective;
    private Button btnUp, btnDown, btnLeft, btnRight, btnInteract;

    private int health = 100;
    private int currentRoom = 1;
    private boolean hasKey = false;
    private boolean hasMedkit = true;
    private boolean isGameOver = false;
    private boolean isEscaped = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvHealth = findViewById(R.id.tvHealth);
        tvRoom = findViewById(R.id.tvRoom);
        tvRoomScene = findViewById(R.id.tvRoomScene);
        tvObjective = findViewById(R.id.tvObjective);

        btnUp = findViewById(R.id.btnUp);
        btnDown = findViewById(R.id.btnDown);
        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);
        btnInteract = findViewById(R.id.btnInteract);

        btnUp.setOnClickListener(v -> move("UP"));
        btnDown.setOnClickListener(v -> move("DOWN"));
        btnLeft.setOnClickListener(v -> move("LEFT"));
        btnRight.setOnClickListener(v -> move("RIGHT"));
        btnInteract.setOnClickListener(v -> handleInteractOrRestart());

        updateScreen();
    }

    private void move(String direction) {
        if (isGameOver || isEscaped) {
            Toast.makeText(this, "Round ended! Tap RESTART to play again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("UP".equals(direction) || "RIGHT".equals(direction)) {
            if (currentRoom < 4) {
                currentRoom++;
                Toast.makeText(this, "Moved " + direction + " to Room 0" + currentRoom, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "You are already in Room 04!", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (currentRoom > 1) {
                currentRoom--;
                Toast.makeText(this, "Moved " + direction + " to Room 0" + currentRoom, Toast.LENGTH_SHORT).show();
            } else {
                takeDamage(10, "Locked door blocked you! (-10 HP)");
                if (isGameOver) {
                    return;
                }
            }
        }

        if (currentRoom == 3 && ("DOWN".equals(direction) || "LEFT".equals(direction))) {
            takeDamage(25, "Something attacked you in Room 03! (-25 HP)");
            if (isGameOver) {
                return;
            }
        }

        updateScreen();
    }

    private void takeDamage(int amount, String message) {
        health = Math.max(0, health - amount);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        if (health == 0) {
            isGameOver = true;
            showGameOver();
        } else {
            updateScreen();
        }
    }

    private void handleInteractOrRestart() {
        if (isGameOver || isEscaped) {
            restartGame();
            return;
        }

        if (currentRoom == 1) {
            Toast.makeText(this, "Clue: Check the Patient Room (Room 02) for the key!", Toast.LENGTH_SHORT).show();

        } else if (currentRoom == 2 && !hasKey) {
            hasKey = true;
            Toast.makeText(this, "You found the hospital key!", Toast.LENGTH_SHORT).show();
            updateScreen();

        } else if (currentRoom == 3 && hasMedkit) {
            hasMedkit = false;
            int beforeHealth = health;
            health = Math.min(100, health + 15);
            int healed = health - beforeHealth;
            Toast.makeText(this, "Used a medkit! (+" + healed + " HP)", Toast.LENGTH_SHORT).show();
            updateScreen();

        } else if (currentRoom == 4 && hasKey) {
            isEscaped = true;
            showWinScreen();

        } else if (currentRoom == 4 && !hasKey) {
            takeDamage(15, "Exit is locked! Find the key in Room 02. (-15 HP)");

        } else {
            Toast.makeText(this, "Nothing else to interact with here!", Toast.LENGTH_SHORT).show();
        }
    }

    private void setMovementButtonsEnabled(boolean enabled) {
        btnUp.setEnabled(enabled);
        btnDown.setEnabled(enabled);
        btnLeft.setEnabled(enabled);
        btnRight.setEnabled(enabled);
    }

    private String getKeyStatusText() {
        return hasKey ? "KEY: FOUND" : "KEY: NOT FOUND";
    }

    private void showWinScreen() {
        setMovementButtonsEnabled(false);
        tvHealth.setText("HEALTH: " + health);
        tvRoom.setText("ESCAPED");
        tvRoomScene.setText("CONGRATULATIONS!\n\nYOU ESCAPED THE HOSPITAL!");
        tvObjective.setText(getKeyStatusText() + " | Tap RESTART to play again");
        btnInteract.setText("RESTART");
    }

    private void showGameOver() {
        setMovementButtonsEnabled(false);
        tvHealth.setText("HEALTH: 0");
        tvRoom.setText("GAME OVER");
        tvRoomScene.setText("YOU COLLAPSED!\n\nYour health reached 0 inside the hospital.");
        tvObjective.setText(getKeyStatusText() + " | Tap RESTART to try again");
        btnInteract.setText("RESTART");
    }

    private void restartGame() {
        health = 100;
        currentRoom = 1;
        hasKey = false;
        hasMedkit = true;
        isGameOver = false;
        isEscaped = false;
        setMovementButtonsEnabled(true);
        btnInteract.setText("INTERACT");
        Toast.makeText(this, "Game restarted!", Toast.LENGTH_SHORT).show();
        updateScreen();
    }

    private void updateScreen() {
        if (isGameOver) {
            showGameOver();
            return;
        }
        if (isEscaped) {
            showWinScreen();
            return;
        }

        setMovementButtonsEnabled(true);
        tvHealth.setText("HEALTH: " + health);
        tvRoom.setText("ROOM: 0" + currentRoom);

        if (currentRoom == 1) {
            tvRoomScene.setText(
                    "EMERGENCY ROOM\n\nYou are trapped inside the hospital...\nPress INTERACT for a clue or move UP/RIGHT."
            );
        } else if (currentRoom == 2) {
            tvRoomScene.setText(
                    "PATIENT ROOM\n\nLook carefully! Press INTERACT to search for the key."
            );
        } else if (currentRoom == 3) {
            tvRoomScene.setText(
                    "HOSPITAL CORRIDOR\n\nSomething is watching you...\nPress INTERACT for a medkit or avoid DOWN/LEFT!"
            );
        } else if (currentRoom == 4) {
            tvRoomScene.setText(
                    "EXIT ROOM\n\nFind the exit and escape!"
            );
        }

        if (!hasKey) {
            tvObjective.setText("OBJECTIVE: Find the hospital key (" + getKeyStatusText() + ")");
        } else {
            tvObjective.setText("OBJECTIVE: Go to Room 04 & press INTERACT (" + getKeyStatusText() + ")");
        }
    }
}