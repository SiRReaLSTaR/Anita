package com.white.anita;
import android.content.*;
import android.app.AlarmManager;
public final class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(i==null)return;String action=i.getAction();
  if(ReminderAccess.FIRE.equals(action)){int id=i.getIntExtra("id",0);if(id>0)ReminderAccess.fire(c,id);return;}
  if(Intent.ACTION_BOOT_COMPLETED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)||AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED.equals(action))ReminderAccess.restore(c);
 }
}
