package dev.rcn3.control;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * How the patched flight application is produced, and why.
 */
public final class PatchGuideActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B1220"));
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText(R.string.guide_title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        root.addView(title);

        TextView body = new TextView(this);
        body.setText(R.string.guide_body);
        body.setTextColor(Color.parseColor("#C7D2DE"));
        body.setTextSize(15);
        body.setPadding(0, dp(12), 0, 0);
        root.addView(body);

        setContentView(root);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
