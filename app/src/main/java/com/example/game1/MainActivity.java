package com.example.game1;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private View boxTopLeft;
    private View boxTopRight;
    private View boxCenter;
    private View boxBottomLeft;
    private View boxBottomRight;

    private Button btnRotateLeft;
    private Button btnRotateRight;
    private Button btnRandomColors;

    private static final String PREFS_NAME = "game1_prefs";
    private static final String KEY_COLORS_PREFIX = "color_";
    private static final String KEY_RANDOM_COUNT = "random_count";

    private int randomCount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        boxTopLeft = findViewById(R.id.boxTopLeft);
        boxTopRight = findViewById(R.id.boxTopRight);
        boxCenter = findViewById(R.id.boxCenter);
        boxBottomLeft = findViewById(R.id.boxBottomLeft);
        boxBottomRight = findViewById(R.id.boxBottomRight);

        btnRotateLeft = findViewById(R.id.btnRotateLeft);
        btnRotateRight = findViewById(R.id.btnRotateRight);
        btnRandomColors = findViewById(R.id.btnRandomColors);

        loadState();

        btnRandomColors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setRandomDistinctColors();
                randomCount++;
                saveState();
                Toast.makeText(MainActivity.this,
                        "Đã đổi màu " + randomCount + " lần",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnRotateLeft.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rotateOuterLeft();
                saveColorsOnly();
            }
        });

        btnRotateRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rotateOuterRight();
                saveColorsOnly();
            }
        });
    }

    private void setRandomDistinctColors() {
        int[] colors = new int[5];
        for (int i = 0; i < 5; i++) {
            colors[i] = generateRandomColor();
            // Đảm bảo không trùng với các màu trước đó
            for (int j = 0; j < i; j++) {
                if (colors[i] == colors[j]) {
                    i--;
                    break;
                }
            }
        }

        boxTopLeft.setBackgroundColor(colors[0]);
        boxTopRight.setBackgroundColor(colors[1]);
        boxCenter.setBackgroundColor(colors[2]);
        boxBottomLeft.setBackgroundColor(colors[3]);
        boxBottomRight.setBackgroundColor(colors[4]);
    }

    private int generateRandomColor() {
        int r = (int) (Math.random() * 256);
        int g = (int) (Math.random() * 256);
        int b = (int) (Math.random() * 256);
        return Color.rgb(r, g, b);
    }

    // Xoay trái: vòng ngoài từ phải qua trái
    private void rotateOuterLeft() {
        int cTopLeft = getViewColor(boxTopLeft);
        int cTopRight = getViewColor(boxTopRight);
        int cBottomRight = getViewColor(boxBottomRight);
        int cBottomLeft = getViewColor(boxBottomLeft);

        // Dịch chuyển màu theo thứ tự: TopRight -> TopLeft -> BottomLeft -> BottomRight -> TopRight (xoay trái)
        boxTopLeft.setBackgroundColor(cTopRight);
        boxBottomLeft.setBackgroundColor(cTopLeft);
        boxBottomRight.setBackgroundColor(cBottomLeft);
        boxTopRight.setBackgroundColor(cBottomRight);
    }

    // Xoay phải: vòng ngoài từ trái qua phải
    private void rotateOuterRight() {
        int cTopLeft = getViewColor(boxTopLeft);
        int cTopRight = getViewColor(boxTopRight);
        int cBottomRight = getViewColor(boxBottomRight);
        int cBottomLeft = getViewColor(boxBottomLeft);

        // Dịch chuyển màu theo thứ tự: TopLeft -> TopRight -> BottomRight -> BottomLeft -> TopLeft (xoay phải)
        boxTopRight.setBackgroundColor(cTopLeft);
        boxBottomRight.setBackgroundColor(cTopRight);
        boxBottomLeft.setBackgroundColor(cBottomRight);
        boxTopLeft.setBackgroundColor(cBottomLeft);
    }

    private int getViewColor(View view) {
        Object tag = view.getTag();
        if (tag instanceof Integer) {
            return (Integer) tag;
        }
        // Fallback nếu chưa lưu trong tag
        return Color.WHITE;
    }

    private void saveColorsOnly() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_COLORS_PREFIX + "0", getViewColor(boxTopLeft));
        editor.putInt(KEY_COLORS_PREFIX + "1", getViewColor(boxTopRight));
        editor.putInt(KEY_COLORS_PREFIX + "2", getViewColor(boxCenter));
        editor.putInt(KEY_COLORS_PREFIX + "3", getViewColor(boxBottomLeft));
        editor.putInt(KEY_COLORS_PREFIX + "4", getViewColor(boxBottomRight));
        editor.apply();
    }

    private void saveState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putInt(KEY_COLORS_PREFIX + "0", getBackgroundColor(boxTopLeft));
        editor.putInt(KEY_COLORS_PREFIX + "1", getBackgroundColor(boxTopRight));
        editor.putInt(KEY_COLORS_PREFIX + "2", getBackgroundColor(boxCenter));
        editor.putInt(KEY_COLORS_PREFIX + "3", getBackgroundColor(boxBottomLeft));
        editor.putInt(KEY_COLORS_PREFIX + "4", getBackgroundColor(boxBottomRight));

        editor.putInt(KEY_RANDOM_COUNT, randomCount);
        editor.apply();
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        int defaultColor1 = Color.parseColor("#A8E6CF");
        int defaultColor2 = Color.parseColor("#FF8ED9");
        int defaultColor3 = Color.parseColor("#B3E5FC");
        int defaultColor4 = Color.parseColor("#B0BEC5");
        int defaultColor5 = Color.parseColor("#FFE0B2");

        int c0 = prefs.getInt(KEY_COLORS_PREFIX + "0", defaultColor1);
        int c1 = prefs.getInt(KEY_COLORS_PREFIX + "1", defaultColor2);
        int c2 = prefs.getInt(KEY_COLORS_PREFIX + "2", defaultColor3);
        int c3 = prefs.getInt(KEY_COLORS_PREFIX + "3", defaultColor4);
        int c4 = prefs.getInt(KEY_COLORS_PREFIX + "4", defaultColor5);

        boxTopLeft.setBackgroundColor(c0);
        boxTopRight.setBackgroundColor(c1);
        boxCenter.setBackgroundColor(c2);
        boxBottomLeft.setBackgroundColor(c3);
        boxBottomRight.setBackgroundColor(c4);

        randomCount = prefs.getInt(KEY_RANDOM_COUNT, 0);
    }

    private int getBackgroundColor(View view) {
        // Lấy màu từ BackgroundDrawable nếu có, nếu không dùng màu trắng
        if (view.getBackground() != null) {
            try {
                return ((android.graphics.drawable.ColorDrawable) view.getBackground()).getColor();
            } catch (ClassCastException e) {
                return Color.WHITE;
            }
        }
        return Color.WHITE;
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveState();
    }
}
