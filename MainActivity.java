package lk.tamilcalendar;

import android.app.*;
import android.content.*;
import android.os.*;
import android.webkit.*;
import java.util.Calendar;
import org.json.*;

public class MainActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    WebView w = new WebView(this);
    w.setFitsSystemWindows(true);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.addJavascriptInterface(this, "Android");
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
  }

  private PendingIntent pending(int id, String text) {
    Intent i = new Intent(this, Reminder.class).putExtra("text", text);
    return PendingIntent.getBroadcast(this, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }

  @JavascriptInterface public void schedule(String json, int when, String prefix) throws JSONException {
    AlarmManager am = getSystemService(AlarmManager.class);
    for (int id = 0; id < 100; id++) am.cancel(pending(id, ""));
    JSONArray days = new JSONArray(json);
    for (int k = 0; k < days.length(); k++) {
      JSONObject d = days.getJSONObject(k);
      Calendar c = Calendar.getInstance();
      c.clear();
      // Sample dates are all in January 2027
      c.set(2027, Calendar.JANUARY, d.getInt("day"), when == 1 ? 18 : when == 0 ? 9 : 6, 0);
      c.add(Calendar.DAY_OF_MONTH, when == 0 ? -7 : when == 1 ? -1 : 0);
      if (c.getTimeInMillis() > System.currentTimeMillis())
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(),
            pending(d.getInt("id"), prefix + d.getString("name") + " (Jan " + d.getInt("day") + ")"));
    }
  }

  @JavascriptInterface public void test(String text) {
    new Reminder().onReceive(this, new Intent().putExtra("text", text));
  }
}
