package lk.tamilcalendar;

import android.app.*;
import android.content.*;

public class Reminder extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    NotificationManager m = c.getSystemService(NotificationManager.class);
    m.createNotificationChannel(new NotificationChannel("days", "Special days", NotificationManager.IMPORTANCE_HIGH));
    String text = i.getStringExtra("text");
    PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    m.notify(text.hashCode(), new Notification.Builder(c, "days")
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle("Tamil Calendar").setContentText(text)
        .setContentIntent(open).setAutoCancel(true).build());
  }
}
