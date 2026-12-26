package aster.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@CapacitorPlugin(name = "AsterUpdate")
public class AsterUpdatePlugin extends Plugin {
  // fixed on purpose: the web page cannot make the app install anything else
  private static final String APK_URL =
    "https://github.com/xionaiofficial/aster-app/releases/latest/download/aster.apk";

  @PluginMethod
  public void install(PluginCall call) {
    if (Build.VERSION.SDK_INT >= 26 && !getContext().getPackageManager().canRequestPackageInstalls()) {
      getActivity().startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        Uri.parse("package:" + getContext().getPackageName())));
      call.reject("permission");
      return;
    }
    new Thread(() -> {
      try {
        HttpURLConnection http = (HttpURLConnection) new URL(APK_URL).openConnection();
        http.setConnectTimeout(20000);
        http.setReadTimeout(30000);
        if (http.getResponseCode() != 200) throw new Exception("http " + http.getResponseCode());
        long total = http.getContentLength(), done = 0;
        int last = -1;
        File apk = new File(getContext().getCacheDir(), "aster-update.apk");
        try (InputStream in = http.getInputStream(); OutputStream out = new FileOutputStream(apk)) {
          byte[] buf = new byte[65536];
          for (int n; (n = in.read(buf)) != -1; ) {
            out.write(buf, 0, n);
            done += n;
            int percent = total > 0 ? (int) (done * 100 / total) : 0;
            if (percent != last) {
              last = percent;
              notifyListeners("progress", new JSObject().put("percent", percent));
            }
          }
        }
        if (total > 0 && done != total) throw new Exception("incomplete download");
        Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", apk);
        Intent open = new Intent(Intent.ACTION_VIEW)
          .setDataAndType(uri, "application/vnd.android.package-archive")
          .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(open);
        call.resolve();
      } catch (Exception e) {
        call.reject(String.valueOf(e.getMessage()));
      }
    }).start();
  }
}
