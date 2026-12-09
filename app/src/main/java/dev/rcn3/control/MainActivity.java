package dev.rcn3.control;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Home screen: the flight app state, the last region write result, and the
 * actions that matter in the field.
 */
public final class MainActivity extends Activity {

    private TextView statusView;
    private TextView detailView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B1220"));
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(R.string.app_subtitle);
        subtitle.setTextColor(Color.parseColor("#9FB3C8"));
        subtitle.setTextSize(14);
        root.addView(subtitle);

        statusView = new TextView(this);
        statusView.setTextColor(Color.WHITE);
        statusView.setTextSize(18);
        statusView.setPadding(0, dp(20), 0, dp(4));
        root.addView(statusView);

        detailView = new TextView(this);
        detailView.setTextColor(Color.parseColor("#9FB3C8"));
        detailView.setTextSize(14);
        root.addView(detailView);

        root.addView(spacer(dp(18)));
        root.addView(button(getString(R.string.action_fcc), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyRegion(true);
            }
        }));
        root.addView(button(getString(R.string.action_ce), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyRegion(false);
            }
        }));
        root.addView(button(getString(R.string.action_region), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RegionActivity.class));
            }
        }));
        root.addView(button(getString(R.string.action_guide), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, PatchGuideActivity.class));
            }
        }));

        TextView footer = new TextView(this);
        footer.setText(R.string.footer_note);
        footer.setTextColor(Color.parseColor("#5E7288"));
        footer.setTextSize(12);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(24), 0, 0);
        root.addView(footer);

        setContentView(root);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void applyRegion(final boolean worldwide) {
        detailView.setText(getString(R.string.applying));
        new Thread(new Runnable() {
            @Override
            public void run() {
                final int sent = LinkWriter.applyRegion(worldwide);
                final String mode = worldwide ? "FCC" : "CE";
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (sent >= 10) {
                            detailView.setText(getString(R.string.applied, mode, sent));
                        } else if (sent > 0) {
                            detailView.setText(getString(R.string.partial, sent));
                        } else {
                            detailView.setText(getString(R.string.no_link));
                        }
                    }
                });
            }
        }, "link-write").start();
    }

    private void refresh() {
        boolean installed = LinkProbe.flightAppInstalled(this);
        statusView.setText(installed ? getString(R.string.flight_installed)
                : getString(R.string.flight_missing));
        detailView.setText(installed ? getString(R.string.flight_hint)
                : getString(R.string.no_link));
    }

    private Button button(String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.parseColor("#14532D"));
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, dp(4));
        button.setLayoutParams(params);
        return button;
    }

    private View spacer(int height) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, height));
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
