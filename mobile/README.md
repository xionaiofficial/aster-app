# Aster على أندرويد
1. رابط الموقع موجود في `capacitor.config.json`.
2. هنا: `npm i @capacitor/core @capacitor/cli @capacitor/android && npx cap add android`
3. انسخ `AsterIconPlugin.java` جنب MainActivity، وضيف في onCreate قبل super: `registerPlugin(AsterIconPlugin.class);`
4. انسخ فولدرات mipmap من `icons/classic` و`icons/xmas` جوه `android/app/src/main/res`.
5. في AndroidManifest.xml شيل intent-filter بتاع LAUNCHER من MainActivity، وضيف جوه application:
```xml
<activity-alias android:name=".IconClassic" android:targetActivity=".MainActivity" android:icon="@mipmap/ic_classic" android:roundIcon="@mipmap/ic_classic" android:exported="true" android:enabled="true">
  <intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent-filter>
</activity-alias>
<activity-alias android:name=".IconXmas" android:targetActivity=".MainActivity" android:icon="@mipmap/ic_xmas" android:roundIcon="@mipmap/ic_xmas" android:exported="true" android:enabled="false">
  <intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent-filter>
</activity-alias>
```
6. `npx cap open android` وابني الـ APK.

ملاحظة: جوجل بتمنع تسجيل الدخول جوه WebView، فالدخول محتاج إضافة Google Sign-In أصلية.
