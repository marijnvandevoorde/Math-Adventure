package co.smallvictories.rekenavontuur;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.webkit.JavascriptInterface;

/**
 * Exposed to the page as {@code window.AndroidReview}. The web app calls
 * {@link #request()} only after a grown-up has passed its parental gate; the
 * frequency limits live in the web app.
 *
 * <p>It opens the app's Play Store page rather than the Play In-App Review
 * sheet: that API is quota-limited, shows nothing for sideloaded or test
 * installs, never says whether it showed, and Google says not to trigger it
 * from a button. After a grown-up chose "Write a review", nothing happening
 * is the worst outcome.
 */
final class ReviewBridge {

    static final String NAME = "AndroidReview";

    private final Activity activity;

    ReviewBridge(Activity activity) {
        this.activity = activity;
    }

    /** Called on the WebView's JavaBridge thread. */
    @JavascriptInterface
    public void request() {
        // getPackageName() is the applicationId (co.smallvictories.mathadventure).
        String id = activity.getPackageName();
        activity.runOnUiThread(() -> {
            if (activity.isFinishing()) return;
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=" + id)));
            } catch (ActivityNotFoundException e) {
                // No Play Store app: let the browser show the listing.
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=" + id)));
                } catch (ActivityNotFoundException ignored) {
                    // Nothing on the device opens URLs.
                }
            }
        });
    }
}
