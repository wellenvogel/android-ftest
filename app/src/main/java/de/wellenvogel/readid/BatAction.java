package de.wellenvogel.readid;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

public class BatAction extends TestAction{
    public BatAction(){
        title="Battery";
    }

    @Override
    void action(Context ctx, StringBuilder result) {
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = ctx.registerReceiver(null, ifilter);
        if (batteryStatus.hasExtra(BatteryManager.EXTRA_PRESENT)){
            result.append("BAT present ").append(batteryStatus.getBooleanExtra(BatteryManager.EXTRA_PRESENT,false));
        }
        else{
            result.append("BAT no present info");
        }
    }
}
