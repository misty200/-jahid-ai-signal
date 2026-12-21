package com.aibotsignal.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    EditText prices;
    TextView result;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(25, 40, 25, 25);
        layout.setBackgroundColor(Color.rgb(15, 25, 40));

        TextView title = new TextView(this);
        title.setText("AI BOT SIGNAL");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        prices = new EditText(this);
        prices.setHint("Enter candle closing prices");
        prices.setTextColor(Color.WHITE);
        layout.addView(prices);

        Button scan = new Button(this);
        scan.setText("SCAN MARKET");
        layout.addView(scan);

        result = new TextView(this);
        result.setText("WAITING FOR SCAN");
        result.setTextSize(25);
        result.setTextColor(Color.YELLOW);
        layout.addView(result);

        scan.setOnClickListener(v -> {
            result.setText("WAIT");
            result.setTextColor(Color.YELLOW);
        });

        setContentView(layout);
    }
}
