package dev.rcn3.control;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Region detail: what FCC and CE mean here, and the buttons to apply them.
 */
public final class RegionActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B1220"));
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText(R.string.region_title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        root.addView(title);

        TextView body = new TextView(this);
        body.setText(R.string.region_body);
        body.setTextColor(Color.parseColor("#C7D2DE"));
        body.setTextSize(15);
        body.setPadding(0, dp(12), 0, dp(12));
        root.addView(body);

        root.addView(button(getString(R.string.action_fcc), true));
        root.addView(button(getString(R.string.action_ce), false));

        TextView note = new TextView(this);
        note.setText(R.string.region_note);
        note.setTextColor(Color.parseColor("#9FB3C8"));
        note.setTextSize(13);
        note.setPadding(0, dp(16), 0, 0);
        root.addView(note);

        setContentView(root);
    }

    private Button button(String label, final boolean worldwide) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.parseColor("#14532D"));
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        LinkWriter.applyRegion(worldwide);
                    }
                }, "link-write").start();
                finish();
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, dp(4));
        button.setLayoutParams(params);
        return button;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
