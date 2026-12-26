package aster.app;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "AsterIcon")
public class AsterIconPlugin extends Plugin {
  @PluginMethod
  public void set(PluginCall call) {
    String name = call.getString("name", "classic");
    String on = name.equals("xmas") ? ".IconXmas" : ".IconClassic";
    String off = name.equals("xmas") ? ".IconClassic" : ".IconXmas";
    toggle(on, PackageManager.COMPONENT_ENABLED_STATE_ENABLED);
    toggle(off, PackageManager.COMPONENT_ENABLED_STATE_DISABLED);
    call.resolve();
  }
  private void toggle(String alias, int state) {
    String pkg = getContext().getPackageName();
    getContext().getPackageManager().setComponentEnabledSetting(
      new ComponentName(pkg, pkg + alias), state, PackageManager.DONT_KILL_APP);
  }
}
