import os

res_dir = os.path.expanduser("~/SahadToolAPK/app/src/main")
java_dir = os.path.join(res_dir, "java/com/sahad/toolpro")

manifest_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="Sahad Tool Pro"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|screenLayout|keyboard|keyboardHidden|uiMode"
            android:exported="true"
            android:launchMode="singleTask"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <service
            android:name=".FloatingToolService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="specialUse">
            <property
                android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
                android:value="Floating browser automation overlay widget" />
        </service>
    </application>
</manifest>
'''

ball_bg_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#0B1120" />
    <stroke android:width="2.5dp" android:color="#FF1E42" />
</shape>
'''

badge_bg_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#1E293B" />
    <stroke android:width="1dp" android:color="#334155" />
    <corners android:radius="20dp" />
</shape>
'''

overlay_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">

    <FrameLayout
        android:id="@+id/ballLayout"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:background="@drawable/ball_bg"
        android:padding="4dp">
        <FrameLayout android:id="@+id/bgWebHost" android:layout_width="1dp" android:layout_height="1dp" android:layout_gravity="center" />
        <ImageView android:id="@+id/ivFloatingBall" android:layout_width="match_parent" android:layout_height="match_parent" android:contentDescription="Ball" android:src="@mipmap/ic_launcher" />
    </FrameLayout>

    <LinearLayout
        android:id="@+id/panelLayout"
        android:layout_width="346dp"
        android:layout_height="wrap_content"
        android:background="@drawable/card_bg"
        android:orientation="vertical"
        android:padding="8dp"
        android:visibility="gone">

        <LinearLayout
            android:id="@+id/widgetHeader"
            android:layout_width="match_parent"
            android:layout_height="34dp"
            android:layout_marginBottom="6dp"
            android:background="#0B1120"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="8dp">
            <TextView android:id="@+id/tvWidgetStatus" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="Sahad ● READY" android:textColor="#38BDF8" android:textSize="12sp" android:textStyle="bold" />
            <Button android:id="@+id/btnMinimizeWidget" android:layout_width="32dp" android:layout_height="26dp" android:layout_marginEnd="4dp" android:background="@drawable/btn_dark" android:padding="0dp" android:text="➖" android:textColor="#F9FAFB" android:textSize="11sp" />
            <Button android:id="@+id/btnCloseWidget" android:layout_width="32dp" android:layout_height="26dp" android:background="@drawable/btn_gold" android:padding="0dp" android:text="✖" android:textColor="#FFFFFF" android:textSize="11sp" />
        </LinearLayout>

        <LinearLayout android:layout_width="match_parent" android:layout_height="304dp" android:baselineAligned="false" android:orientation="horizontal">
            <!-- Left Column: Tab 1 = Log | Tab 2 = WebView -->
            <LinearLayout android:layout_width="0dp" android:layout_height="match_parent" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="#0B1120" android:orientation="vertical" android:padding="6dp">
                <LinearLayout android:layout_width="match_parent" android:layout_height="30dp" android:layout_marginBottom="6dp" android:orientation="horizontal">
                    <Button android:id="@+id/btnWTabLog" android:layout_width="0dp" android:layout_height="28dp" android:layout_marginEnd="4dp" android:layout_weight="1" android:background="@drawable/btn_primary" android:padding="0dp" android:text="📜 Log" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="11sp" android:textStyle="bold" />
                    <Button android:id="@+id/btnWTabWeb" android:layout_width="0dp" android:layout_height="28dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🌐 Web" android:textAllCaps="false" android:textColor="#D1D5DB" android:textSize="11sp" android:textStyle="bold" />
                </LinearLayout>
                <FrameLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
                    <FrameLayout android:id="@+id/wWebContainer" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#000000" android:clickable="true" android:focusable="true" />
                    <com.sahad.toolpro.NoJumpScrollView android:id="@+id/wLogScrollView" android:layout_width="match_parent" android:layout_height="match_parent" android:background="@drawable/input_bg" android:clickable="true" android:focusable="true" android:nestedScrollingEnabled="true" android:padding="6dp">
                        <TextView android:id="@+id/wTvLog" android:layout_width="match_parent" android:layout_height="wrap_content" android:focusable="false" android:focusableInTouchMode="false" android:fontFamily="monospace" android:text="Ready." android:textColor="#A7F3D0" android:textSize="9.5sp" />
                    </com.sahad.toolpro.NoJumpScrollView>
                </FrameLayout>
            </LinearLayout>

            <!-- Right Column: Inputs & Controls -->
            <LinearLayout android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:background="#0B1120" android:orientation="vertical" android:padding="6dp">
                <EditText android:id="@+id/wEtEmail" android:layout_width="match_parent" android:layout_height="35dp" android:layout_marginBottom="5dp" android:background="@drawable/input_bg" android:hint="Email" android:inputType="textEmailAddress" android:paddingHorizontal="8dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="11sp" />
                <EditText android:id="@+id/wEtUsername" android:layout_width="match_parent" android:layout_height="35dp" android:layout_marginBottom="5dp" android:background="@drawable/input_bg" android:hint="Username" android:inputType="text" android:paddingHorizontal="8dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="11sp" />
                <EditText android:id="@+id/wEtPassword" android:layout_width="match_parent" android:layout_height="35dp" android:layout_marginBottom="6dp" android:background="@drawable/input_bg" android:hint="Password" android:inputType="textPassword" android:paddingHorizontal="8dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="11sp" />
                <LinearLayout android:layout_width="match_parent" android:layout_height="33dp" android:layout_marginBottom="7dp" android:orientation="horizontal">
                    <Button android:id="@+id/wBtnStart" android:layout_width="0dp" android:layout_height="33dp" android:layout_marginEnd="4dp" android:layout_weight="1.8" android:background="@drawable/btn_primary" android:padding="0dp" android:text="🚀 Start" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="11sp" android:textStyle="bold" />
                    <Button android:id="@+id/wBtnStop" android:layout_width="0dp" android:layout_height="33dp" android:layout_marginEnd="4dp" android:layout_weight="0.8" android:background="@drawable/btn_gold" android:padding="0dp" android:text="🛑" android:textColor="#FFFFFF" android:textSize="11sp" />
                    <Button android:id="@+id/wBtnReset" android:layout_width="0dp" android:layout_height="33dp" android:layout_weight="0.8" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🧹" android:textColor="#D1D5DB" android:textSize="11sp" />
                </LinearLayout>
                <EditText android:id="@+id/wEtCode" android:layout_width="match_parent" android:layout_height="35dp" android:layout_marginBottom="5dp" android:background="@drawable/input_bg" android:hint="OTP Code" android:inputType="text" android:paddingHorizontal="8dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="11sp" />
                <Button android:id="@+id/wBtnPasteSubmit" android:layout_width="match_parent" android:layout_height="35dp" android:layout_marginBottom="7dp" android:background="@drawable/btn_green" android:padding="0dp" android:text="📋 Paste &amp; Submit" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="11sp" android:textStyle="bold" />
                <LinearLayout android:layout_width="match_parent" android:layout_height="33dp" android:orientation="horizontal">
                    <Button android:id="@+id/wBtnCopyKey" android:layout_width="0dp" android:layout_height="33dp" android:layout_marginEnd="4dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🔑 Key" android:textAllCaps="false" android:textColor="#FDE68A" android:textSize="11sp" />
                    <Button android:id="@+id/wBtnCopyCookies" android:layout_width="0dp" android:layout_height="33dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🍪 Cookie" android:textAllCaps="false" android:textColor="#A7F3D0" android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</FrameLayout>
'''

activity_main_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#050811"
    android:orientation="vertical">

    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:background="#0B1120" android:orientation="vertical" android:paddingHorizontal="14dp" android:paddingTop="10dp" android:paddingBottom="8dp">
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:gravity="center_vertical" android:orientation="horizontal">
            <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical">
                <TextView android:id="@+id/tvHeader" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Sahad Tool Pro" android:textColor="#FFFFFF" android:textSize="20sp" android:textStyle="bold" />
                <LinearLayout android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:orientation="horizontal">
                    <TextView android:id="@+id/tvStatusBadge" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginEnd="6dp" android:background="@drawable/badge_bg" android:paddingHorizontal="8dp" android:paddingVertical="2dp" android:text="● READY" android:textColor="#9CA3AF" android:textSize="10sp" android:textStyle="bold" />
                    <TextView android:id="@+id/tvDoneCount" android:layout_width="wrap_content" android:layout_height="wrap_content" android:background="@drawable/badge_bg" android:paddingHorizontal="8dp" android:paddingVertical="2dp" android:text="Done: 0" android:textColor="#34D399" android:textSize="10sp" android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>
            <Button android:id="@+id/btnToggleFloating" android:layout_width="wrap_content" android:layout_height="36dp" android:background="@drawable/btn_dark" android:paddingHorizontal="10dp" android:text="🎈 Bubble: OFF" android:textAllCaps="false" android:textColor="#FDE68A" android:textSize="12sp" android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="10dp" android:orientation="horizontal">
            <Button android:id="@+id/btnTabTool" android:layout_width="0dp" android:layout_height="38dp" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="@drawable/btn_primary" android:text="🛠️ Tool" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="13sp" android:textStyle="bold" />
            <Button android:id="@+id/btnTabWebView" android:layout_width="0dp" android:layout_height="38dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:text="🌐 WebView" android:textAllCaps="false" android:textColor="#D1D5DB" android:textSize="13sp" android:textStyle="bold" />
        </LinearLayout>
    </LinearLayout>

    <FrameLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
        <FrameLayout android:id="@+id/webViewTabContainer" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#000000" android:clickable="true" android:focusable="true" />
        <FrameLayout android:id="@+id/toolTabContainer" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#050811" android:clickable="true" android:focusable="true">
            <com.sahad.toolpro.NoJumpScrollView android:id="@+id/mainScrollView" android:layout_width="match_parent" android:layout_height="match_parent" android:fillViewport="true">
                <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:padding="12dp">
                    <!-- 1. Login Card -->
                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="10dp" android:background="@drawable/card_bg" android:orientation="vertical" android:padding="14dp">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginBottom="10dp" android:text="1. X (Twitter) Login" android:textColor="#60A5FA" android:textSize="15sp" android:textStyle="bold" />
                        <EditText android:id="@+id/etEmail" android:layout_width="match_parent" android:layout_height="44dp" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:hint="Email (অথবা নিচে Username দিন)" android:inputType="textEmailAddress" android:paddingHorizontal="12dp" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="13sp" />
                        <EditText android:id="@+id/etUsername" android:layout_width="match_parent" android:layout_height="44dp" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:hint="Username (Email দিলে খালি রাখুন)" android:inputType="text" android:paddingHorizontal="12dp" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="13sp" />
                        <LinearLayout android:layout_width="match_parent" android:layout_height="44dp" android:layout_marginBottom="10dp" android:background="@drawable/input_bg" android:gravity="center_vertical" android:orientation="horizontal">
                            <EditText android:id="@+id/etPassword" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:background="@android:color/transparent" android:hint="Password" android:inputType="textPassword" android:paddingHorizontal="12dp" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="13sp" />
                            <Button android:id="@+id/btnTogglePass" android:layout_width="40dp" android:layout_height="match_parent" android:background="@android:color/transparent" android:text="👁️" android:textSize="14sp" />
                        </LinearLayout>
                        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal">
                            <Button android:id="@+id/btnStartLogin" android:layout_width="0dp" android:layout_height="44dp" android:layout_marginEnd="6dp" android:layout_weight="1.8" android:background="@drawable/btn_primary" android:text="🚀 Start Login" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="13sp" android:textStyle="bold" />
                            <Button android:id="@+id/btnStop" android:layout_width="0dp" android:layout_height="44dp" android:layout_marginEnd="6dp" android:layout_weight="0.9" android:background="@drawable/btn_gold" android:text="🛑 Stop" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="12sp" android:textStyle="bold" />
                            <Button android:id="@+id/btnClearSession" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="0.9" android:background="@drawable/btn_dark" android:text="🧹 Reset" android:textAllCaps="false" android:textColor="#D1D5DB" android:textSize="12sp" />
                        </LinearLayout>
                    </LinearLayout>

                    <!-- 2. Verification Code -->
                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="10dp" android:background="@drawable/card_bg" android:orientation="vertical" android:padding="12dp">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginBottom="6dp" android:text="2. Verification Code" android:textColor="#FBBF24" android:textSize="14sp" android:textStyle="bold" />
                        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal">
                            <EditText android:id="@+id/etVerifCode" android:layout_width="0dp" android:layout_height="44dp" android:layout_marginEnd="8dp" android:layout_weight="1.1" android:background="@drawable/input_bg" android:hint="Code (অটো পেস্ট হবে)" android:inputType="text" android:paddingHorizontal="10dp" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="12sp" />
                            <Button android:id="@+id/btnSubmitCode" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="1.1" android:background="@drawable/btn_green" android:text="📋 Paste &amp; Submit" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="13sp" android:textStyle="bold" />
                        </LinearLayout>
                    </LinearLayout>

                    <!-- Live Log -->
                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="10dp" android:background="@drawable/card_bg" android:orientation="vertical" android:padding="12dp">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginBottom="6dp" android:text="Live Log" android:textColor="#34D399" android:textSize="14sp" android:textStyle="bold" />
                        <com.sahad.toolpro.NoJumpScrollView android:id="@+id/logScrollView" android:layout_width="match_parent" android:layout_height="170dp" android:background="@drawable/input_bg" android:nestedScrollingEnabled="true" android:padding="10dp">
                            <TextView android:id="@+id/tvLog" android:layout_width="match_parent" android:layout_height="wrap_content" android:focusable="false" android:focusableInTouchMode="false" android:fontFamily="monospace" android:text="Ready." android:textColor="#A7F3D0" android:textIsSelectable="true" android:textSize="11sp" />
                        </com.sahad.toolpro.NoJumpScrollView>
                    </LinearLayout>

                    <!-- 3. 2FA Setup -->
                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="10dp" android:background="@drawable/card_bg" android:orientation="vertical" android:padding="14dp">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginBottom="8dp" android:text="3. 2FA Setup &amp; TOTP" android:textColor="#A78BFA" android:textSize="14sp" android:textStyle="bold" />
                        <EditText android:id="@+id/et2faPassword" android:layout_width="match_parent" android:layout_height="44dp" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:hint="2FA Password (ফাঁকা রাখলে Login Password নিবে)" android:inputType="textPassword" android:paddingHorizontal="12dp" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="13sp" />
                        <Button android:id="@+id/btnStart2fa" android:layout_width="match_parent" android:layout_height="44dp" android:layout_marginBottom="10dp" android:background="@drawable/btn_primary" android:text="🔐 Start 2FA Setup" android:textAllCaps="false" android:textColor="#FFFFFF" android:textStyle="bold" />
                        <EditText android:id="@+id/etSecretKey" android:layout_width="match_parent" android:layout_height="44dp" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:hint="2FA Secret Key (অটো বা ম্যানুয়াল)" android:inputType="textCapCharacters" android:paddingHorizontal="12dp" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="13sp" />
                        <Button android:id="@+id/btnGenTotp" android:layout_width="match_parent" android:layout_height="44dp" android:background="@drawable/btn_gold" android:text="⚡ Generate &amp; Submit TOTP" android:textAllCaps="false" android:textColor="#FFFFFF" android:textStyle="bold" />
                    </LinearLayout>

                    <!-- 2FA Key Result -->
                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="10dp" android:background="@drawable/card_bg" android:orientation="vertical" android:padding="14dp">
                        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="6dp" android:gravity="center_vertical" android:orientation="horizontal">
                            <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="2FA Secret Key" android:textColor="#FBBF24" android:textSize="14sp" android:textStyle="bold" />
                            <TextView android:id="@+id/tvLiveTotp" android:layout_width="wrap_content" android:layout_height="wrap_content" android:background="@drawable/badge_bg" android:paddingHorizontal="8dp" android:paddingVertical="2dp" android:text="⚡ --" android:textColor="#38BDF8" android:textSize="11sp" android:textStyle="bold" />
                        </LinearLayout>
                        <TextView android:id="@+id/tvTotpKeyDisplay" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:fontFamily="monospace" android:padding="10dp" android:text="Not extracted yet" android:textColor="#FDE68A" android:textIsSelectable="true" android:textSize="13sp" />
                        <Button android:id="@+id/btnCopyKey" android:layout_width="match_parent" android:layout_height="42dp" android:background="@drawable/btn_dark" android:text="📋 Copy 2FA Key" android:textAllCaps="false" android:textColor="#F9FAFB" />
                    </LinearLayout>

                    <!-- Cookies Result -->
                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="20dp" android:background="@drawable/card_bg" android:orientation="vertical" android:padding="14dp">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginBottom="6dp" android:text="Cookies" android:textColor="#34D399" android:textSize="14sp" android:textStyle="bold" />
                        <TextView android:id="@+id/tvCookiesDisplay" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:fontFamily="monospace" android:maxLines="6" android:padding="10dp" android:text="No cookies extracted yet" android:textColor="#D1FAE5" android:textIsSelectable="true" android:textSize="11sp" />
                        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal">
                            <Button android:id="@+id/btnCopyCookies" android:layout_width="0dp" android:layout_height="42dp" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="@drawable/btn_green" android:text="📋 Copy Cookies" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="13sp" />
                            <Button android:id="@+id/btnSaveFile" android:layout_width="0dp" android:layout_height="42dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:text="💾 Save File" android:textAllCaps="false" android:textColor="#F9FAFB" android:textSize="13sp" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>
            </com.sahad.toolpro.NoJumpScrollView>
        </FrameLayout>
    </FrameLayout>
</LinearLayout>
'''

tool_engine_kt = r'''package com.sahad.toolpro

import android.annotation.SuppressLint
import android.content.*
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.util.Base64
import android.view.ViewGroup
import android.webkit.*
import android.widget.Toast
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ToolEngine {
    enum class FlowState {
        IDLE, LOGIN_WAIT_USER_INPUT, LOGIN_CLICK_NEXT, LOGIN_WAIT_NEXT_SCREEN,
        LOGIN_CLICK_SIGN_IN, LOGIN_WAIT_HOME, TFA_CLICK_AUTH_APP,
        TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED, TFA_WAIT_QR_OR_KEY, TFA_SUBMIT_TOTP, TFA_WAIT_DONE
    }

    private lateinit var appCtx: Context
    private var webView: WebView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stepRunnable: Runnable? = null

    var isRunning = false
    var currentState = FlowState.IDLE
    var statusText = "● READY"
    var completedCount = 0

    var savedEmail = ""
    var savedUsername = ""
    var savedPassword = ""
    var saved2faPassword = ""

    private var isEmailLoginMode = false
    private var waitingFor2faCode = false
    private var autoCopiedKey = false
    private var autoCopiedCookies = false
    private var loopTicks = 0

    var extractedKey = ""
    var extractedCookies = ""
    val logBuffer = StringBuilder("Ready. Enter credentials and press Start Login.\n")
    private val blockedCookies = setOf("IDE", "__cuid", "NID", "__cf_bm")
    private val listeners = LinkedHashSet<() -> Unit>()

    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }
    private fun notifyListeners() { handler.post { for (l in listeners.toList()) l.invoke() } }

    @SuppressLint("SetJavaScriptEnabled")
    fun ensureWebView(ctx: Context): WebView {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        webView?.let { return it }
        val wv = WebView(appCtx)
        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            userAgentString = WebSettings.getDefaultUserAgent(appCtx).replace("; wv", "")
        }
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(wv, true)
        wv.webChromeClient = WebChromeClient()
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (!url.isNullOrEmpty() && isRunning) appendLog("🌐 Loaded: ${url.take(45)}")
            }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) appendLog("⚠️ Load error: ${error?.description}")
            }
        }
        webView = wv
        return wv
    }

    fun attachWebViewTo(ctx: Context, container: ViewGroup) {
        val wv = ensureWebView(ctx)
        if (wv.parent === container) return
        (wv.parent as? ViewGroup)?.removeView(wv)
        container.addView(wv, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    private val jsHelpers = """
        function isVisible(el){if(!el)return false;var r=el.getBoundingClientRect();return r.width>0&&r.height>0;}
        function setReactVal(el,val){
            if(!el)return false;el.focus();
            var d=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value');
            if(d&&d.set)d.set.call(el,val);else el.value=val;
            try{el.dispatchEvent(new InputEvent('input',{bubbles:true,cancelable:true,inputType:'insertText',data:val}));}
            catch(e){el.dispatchEvent(new Event('input',{bubbles:true}));}
            el.dispatchEvent(new Event('change',{bubbles:true}));
            if(el.value!==val){try{el.select();document.execCommand('insertText',false,val);}catch(e){}}
            return el.value.length>0;
        }
        function pressEnter(el){
            if(!el)return;
            ['keydown','keypress','keyup'].forEach(function(t){
                el.dispatchEvent(new KeyboardEvent(t,{key:'Enter',code:'Enter',keyCode:13,which:13,bubbles:true}));
            });
        }
        function clickAction(el){
            if(!el)return false;
            try{el.scrollIntoView({block:'center'});}catch(e){}
            ['pointerdown','mousedown','pointerup','mouseup','click'].forEach(function(ev){
                try{el.dispatchEvent(new MouseEvent(ev,{bubbles:true,cancelable:true,view:window}));}catch(e){}
            });
            try{el.click();}catch(e){}
            return true;
        }
        function clickBtn(texts){
            var els=Array.prototype.slice.call(document.querySelectorAll('button,[role="button"],input[type="submit"],a'))
                .filter(function(el){return isVisible(el)&&!el.disabled&&el.getAttribute('aria-disabled')!=='true';});
            for(var j=0;j<texts.length;j++){for(var i=0;i<els.length;i++){
                var t=(els[i].innerText||els[i].value||els[i].textContent||'').trim().toLowerCase();
                if(t===texts[j])return clickAction(els[i]);
            }}
            for(var j=0;j<texts.length;j++){for(var i=0;i<els.length;i++){
                var t=(els[i].innerText||els[i].value||els[i].textContent||'').trim().toLowerCase();
                if(t.length<40&&t.indexOf(texts[j])!==-1)return clickAction(els[i]);
            }}
            return false;
        }
        function clickSendCodeExact(){
            var els=Array.prototype.slice.call(document.querySelectorAll('a,button,[role="button"],[role="link"],span'))
                .filter(function(el){return isVisible(el)&&!el.disabled&&el.getAttribute('aria-disabled')!=='true';});
            for(var i=0;i<els.length;i++){
                var t=(els[i].innerText||els[i].textContent||'').trim().toLowerCase();
                if(t==='send code'||t==='send email'){
                    var tg=els[i].closest('a,button,[role="button"],[role="link"]')||els[i];
                    clickAction(els[i]);if(tg!==els[i])clickAction(tg);return true;
                }
            }
            return false;
        }
        function clickSmallText(texts){
            var els=Array.prototype.slice.call(document.querySelectorAll('a,button,[role="button"],[role="link"],span,label,p,div'))
                .filter(function(el){return isVisible(el);});
            els.sort(function(a,b){return (a.innerText||'').length-(b.innerText||'').length;});
            for(var j=0;j<texts.length;j++){for(var i=0;i<els.length;i++){
                var t=(els[i].innerText||els[i].textContent||'').trim().toLowerCase();
                if(t.length>0&&t.length<65&&t.indexOf(texts[j])!==-1){
                    var tg=els[i].closest('a,button,[role="button"],[role="link"]')||els[i];
                    clickAction(els[i]);if(tg!==els[i])clickAction(tg);return true;
                }
            }}
            return false;
        }
        function hasCantScan(){var t=(document.body.innerText||'').toLowerCase();return t.indexOf("can't scan")!==-1||t.indexOf("can’t scan")!==-1||t.indexOf("cant scan")!==-1;}
        function hasXError(){var t=(document.body.innerText||'').toLowerCase();return t.indexOf('something went wrong')!==-1||t.indexOf('try again later')!==-1;}
        function findTotpInput(){
            var sels=['[role="dialog"] input[autocomplete="one-time-code"]','[role="dialog"] input[inputmode="numeric"]','[role="dialog"] input[type="text"]','[role="dialog"] input[type="tel"]','[role="dialog"] input[type="number"]','input[autocomplete="one-time-code"]','input[inputmode="numeric"]','input[name*="code"]','input[id*="code"]','input[data-testid="ocfEnterTextTextInput"]'];
            for(var i=0;i<sels.length;i++){var l=document.querySelectorAll(sels[i]);for(var j=0;j<l.length;j++){if(isVisible(l[j])&&!l[j].closest('[role="search"]'))return l[j];}}
            var ae=document.activeElement;
            if(ae&&ae.tagName==='INPUT'&&isVisible(ae)&&!ae.closest('[role="search"]')){
                var at=(ae.type||'text').toLowerCase();
                if(at!=='checkbox'&&at!=='radio'&&at!=='password'&&at!=='hidden'&&at!=='submit'&&at!=='button')return ae;
            }
            var all=document.querySelectorAll('input');
            for(var k=0;k<all.length;k++){
                var p=all[k],tp=(p.type||'text').toLowerCase();
                var tid=((p.getAttribute('data-testid')||'')+' '+(p.placeholder||'')+' '+(p.id||'')).toLowerCase();
                if(isVisible(p)&&!p.closest('[role="search"]')&&tid.indexOf('search')===-1&&tid.indexOf('username')===-1&&tid.indexOf('email')===-1&&tp!=='checkbox'&&tp!=='radio'&&tp!=='password'&&tp!=='hidden'&&tp!=='submit'&&tp!=='button')return p;
            }
            return null;
        }
        function is2faDone(){
            if(findTotpInput())return false;
            var d=document.querySelector('[role="dialog"]'),t=(document.body.innerText||'').toLowerCase();
            if(t.indexOf("you're all set")!==-1||t.indexOf("you’re all set")!==-1||t.indexOf("two-factor authentication is on")!==-1)return true;
            if(!d){
                var cbs=document.querySelectorAll('input[type="checkbox"]');
                for(var i=0;i<cbs.length;i++)if(cbs[i].checked)return true;
                if(t.indexOf('backup codes')!==-1&&t.indexOf('additional methods')!==-1)return true;
            }
            return false;
        }
        function extractQr(allowSvg){
            var imgs=document.querySelectorAll('img');
            for(var i=0;i<imgs.length;i++){
                var m=imgs[i],r=m.getBoundingClientRect();
                if((m.naturalWidth>=80&&m.naturalHeight>=80)||(r.width>=90&&r.height>=90)){
                    try{m.scrollIntoView({block:'end',inline:'center'});}catch(e){}
                    if(m.src&&m.src.indexOf('data:image/')===0)return{found:true,dataUrl:m.src};
                    try{var c=document.createElement('canvas');c.width=m.naturalWidth||r.width;c.height=m.naturalHeight||r.height;var ctx=c.getContext('2d');ctx.fillStyle='#FFFFFF';ctx.fillRect(0,0,c.width,c.height);ctx.drawImage(m,0,0,c.width,c.height);return{found:true,dataUrl:c.toDataURL('image/png')};}catch(e){return{found:true,dataUrl:''};}
                }
            }
            var cvs=document.querySelectorAll('canvas');
            for(var j=0;j<cvs.length;j++){if(cvs[j].width>=80&&cvs[j].height>=80){try{cvs[j].scrollIntoView({block:'end',inline:'center'});}catch(e){}try{return{found:true,dataUrl:cvs[j].toDataURL('image/png')};}catch(e){return{found:true,dataUrl:''};}}}
            if(allowSvg){var svgs=document.querySelectorAll('svg');for(var k=0;k<svgs.length;k++){var sr=svgs[k].getBoundingClientRect();if(sr.width>=100&&sr.height>=100){try{svgs[k].scrollIntoView({block:'end',inline:'center'});}catch(e){}return{found:true,dataUrl:''};}}}
            return{found:false,dataUrl:''};
        }
        function findCodeInput(){
            var sels=['input[data-testid="ocfEnterTextTextInput"]','input[name="verfication_code"]','input[name="verification_code"]','input[name="code"]','input[autocomplete="one-time-code"]','input[inputmode="numeric"]','input[id*="code"]','input[id*="otp"]'];
            for(var i=0;i<sels.length;i++){var l=document.querySelectorAll(sels[i]);for(var j=0;j<l.length;j++){if(isVisible(l[j])&&!l[j].closest('[role="search"]'))return l[j];}}
            var bt=(document.body.innerText||'').toLowerCase();
            if(bt.indexOf('code')!==-1||bt.indexOf('verify')!==-1||bt.indexOf('sent')!==-1||bt.indexOf('email')!==-1||bt.indexOf('confirm')!==-1){
                var ins=document.querySelectorAll('input[type="text"],input[type="tel"],input[type="number"],input:not([type])');
                for(var k=0;k<ins.length;k++){var p=ins[k],id=((p.id||'')+' '+(p.name||'')+' '+(p.autocomplete||'')).toLowerCase();if(isVisible(p)&&!p.closest('[role="search"]')&&id.indexOf('username')===-1&&id.indexOf('email')===-1&&p.type!=='password')return p;}
            }
            return null;
        }
    """.trimIndent()

    fun startLogin(ctx: Context, email: String, username: String, password: String) {
        val wv = ensureWebView(ctx)
        savedEmail = email.trim(); savedUsername = username.trim(); savedPassword = password
        if (savedEmail.isEmpty() && savedUsername.isEmpty()) { toast("Email অথবা Username দিন!"); return }
        if (savedPassword.isEmpty()) { toast("Password দিন!"); return }
        stopAutomation(); waitingFor2faCode = false; autoCopiedKey = false; autoCopiedCookies = false
        isEmailLoginMode = savedEmail.isNotEmpty()
        logBuffer.clear(); extractedKey = ""; extractedCookies = ""; statusText = "● RUNNING"
        CookieManager.getInstance().removeAllCookies {
            CookieManager.getInstance().flush(); WebStorage.getInstance().deleteAllData(); wv.clearCache(true)
            appendLog("🚀 Starting X Login (${if (isEmailLoginMode) "Email" else "Username"})...")
            isRunning = true; currentState = FlowState.LOGIN_WAIT_USER_INPUT; loopTicks = 0
            wv.loadUrl("https://x.com/i/flow/login"); scheduleNextStep(2200)
        }
        notifyListeners()
    }

    fun start2faFlow(ctx: Context, tfaPass: String) {
        val wv = ensureWebView(ctx)
        saved2faPassword = tfaPass; stopAutomation()
        waitingFor2faCode = false; autoCopiedKey = false; autoCopiedCookies = false; statusText = "● 2FA SETUP"
        appendLog("🔐 Navigating to 2FA Setup..."); isRunning = true; currentState = FlowState.TFA_CLICK_AUTH_APP; loopTicks = 0
        wv.loadUrl("https://x.com/settings/account/login_verification"); scheduleNextStep(2500); notifyListeners()
    }

    fun submitCode(ctx: Context, rawCode: String, onClear: () -> Unit) {
        ensureWebView(ctx)
        var code = rawCode.trim()
        if (code.isEmpty()) {
            val cb = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = cb.primaryClip
            if (clip != null && clip.itemCount > 0) code = clip.getItemAt(0).coerceToText(appCtx).toString().trim()
        }
        if (code.isEmpty()) { toast("Clipboard খালি! আগে কোড কপি করুন।"); return }
        appendLog("📩 Submitting Code ($code)...")
        val safeCode = JSONObject.quote(code)
        val js = "(function(){ $jsHelpers var inp=findCodeInput(); if(!inp){var l=document.querySelectorAll('input[type=\"text\"],input[type=\"tel\"],input[type=\"number\"]');for(var i=0;i<l.length;i++){if(isVisible(l[i])&&!l[i].closest('[role=\"search\"]')){inp=l[i];break;}}} if(!inp||!isVisible(inp))return{ok:false}; setReactVal(inp,$safeCode); setTimeout(function(){if(!clickBtn(['next','continue','verify','submit','confirm']))pressEnter(inp);},500); return{ok:true}; })();"
        evalJs(js) { obj ->
            if (obj?.optBoolean("ok") == true) {
                appendLog("✅ Code submitted."); onClear(); isRunning = true; statusText = "● RUNNING"; loopTicks = 0
                currentState = if (waitingFor2faCode) { waitingFor2faCode = false; FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED } else FlowState.LOGIN_WAIT_HOME
                scheduleNextStep(2500); notifyListeners()
            } else appendLog("⚠️ Code box not found.")
        }
    }

    fun generateAndSubmitTotp(ctx: Context, manualKey: String) {
        ensureWebView(ctx)
        val key = manualKey.trim().ifEmpty { extractedKey }
        if (key.isEmpty()) { toast("2FA Secret Key দিন!"); return }
        val totp = TotpHelper.generateTotp(key)
        if (totp.isEmpty()) { toast("Invalid Secret Key!"); return }
        appendLog("⚡ Generated TOTP: $totp")
        val safeTotp = JSONObject.quote(totp)
        evalJs("(function(){ $jsHelpers var inp=findTotpInput(); if(!inp)return{ok:false}; setReactVal(inp,$safeTotp); setTimeout(function(){if(!clickBtn(['confirm','verify','next','continue','done','submit']))pressEnter(inp);},500); return{ok:true}; })();") { obj ->
            appendLog(if (obj?.optBoolean("ok") == true) "✅ TOTP submitted." else "⚠️ TOTP box not found.")
        }
    }

    fun resetSession(ctx: Context) {
        val wv = ensureWebView(ctx)
        stopAutomation(); waitingFor2faCode = false; autoCopiedKey = false; autoCopiedCookies = false
        CookieManager.getInstance().removeAllCookies(null); CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData(); wv.clearCache(true); wv.loadUrl("about:blank")
        extractedKey = ""; extractedCookies = ""; statusText = "● READY"; logBuffer.clear()
        appendLog("🧹 Session & cookies cleared."); notifyListeners()
    }

    fun stopByUser() {
        if (isRunning) { stopAutomation(); statusText = "● STOPPED"; appendLog("🛑 Stopped by user."); notifyListeners() }
        else toast("Already stopped")
    }

    private fun stopAutomation() { isRunning = false; currentState = FlowState.IDLE; stepRunnable?.let { handler.removeCallbacks(it) }; stepRunnable = null }
    private fun scheduleNextStep(ms: Long) { stepRunnable?.let { handler.removeCallbacks(it) }; if (!isRunning) return; val r = Runnable { runAutomationStep() }; stepRunnable = r; handler.postDelayed(r, ms) }
    private fun heartbeatLog(msg: String) { loopTicks++; if (loopTicks == 1 || loopTicks % 5 == 0) appendLog("$msg (#$loopTicks)") }

    private fun runAutomationStep() {
        if (!isRunning) return
        val wv = webView ?: return
        when (currentState) {
            FlowState.LOGIN_WAIT_USER_INPUT -> {
                val safeId = JSONObject.quote(savedEmail.ifEmpty { savedUsername })
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var inp=document.querySelector('#jf-input-username_or_email,input[autocomplete=\"username\"],input[name=\"text\"]'); if(!inp||!isVisible(inp))return{status:'waiting'}; if(setReactVal(inp,$safeId)&&inp.value.length>0)return{status:'filled'}; return{status:'waiting'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error: Try again later."); stopAutomation(); notifyListeners() }
                        "filled" -> { appendLog("✏️ Input filled. Clicking Next..."); currentState = FlowState.LOGIN_CLICK_NEXT; loopTicks = 0; scheduleNextStep(700) }
                        else -> { heartbeatLog("⏳ Waiting for Email/Username..."); scheduleNextStep(1500) }
                    }
                }
            }
            FlowState.LOGIN_CLICK_NEXT -> {
                evalJs("(function(){ $jsHelpers var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(p&&isVisible(p))return{status:'moved'}; if(findCodeInput()&&!document.querySelector('#jf-input-username_or_email'))return{status:'moved'}; var c=clickBtn(['continue','next','পরবর্তী','চালিয়ে যান','forward']); if(!c){var s=document.querySelector('button[type=\"submit\"]:not([disabled])');if(s&&isVisible(s))c=clickAction(s);} if(!c){var i=document.querySelector('#jf-input-username_or_email,input[autocomplete=\"username\"],input[name=\"text\"]');if(i)pressEnter(i);} return{status:c?'clicked':'enter'}; })();") { obj ->
                    if (obj?.optString("status") == "moved") { currentState = FlowState.LOGIN_WAIT_NEXT_SCREEN; loopTicks = 0; scheduleNextStep(500) }
                    else { heartbeatLog("➡️ Clicking Continue/Next..."); currentState = FlowState.LOGIN_WAIT_NEXT_SCREEN; scheduleNextStep(1800) }
                }
            }
            FlowState.LOGIN_WAIT_NEXT_SCREEN -> {
                if (getRawCookies().contains("auth_token=") || (wv.url ?: "").contains("/home")) {
                    appendLog("🎉 Login successful!"); extractCookiesNow(); start2faFlow(appCtx, saved2faPassword); return
                }
                val sp = JSONObject.quote(savedPassword); val su = JSONObject.quote(savedUsername)
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(p&&isVisible(p)){if(setReactVal(p,$sp)&&p.value.length>0)return{status:'pass'};return{status:'wait'};} var u=document.querySelector('#jf-input-username_or_email,input[autocomplete=\"username\"],input[name=\"text\"]'); if(u&&isVisible(u))return{status:'still_user'}; var ci=findCodeInput(); if(ci){var bt=(document.body.innerText||'').toLowerCase(); if(!$isEmailLoginMode&&(bt.indexOf('phone')!==-1||bt.indexOf('username')!==-1)&&$su.length>0){setReactVal(ci,$su);setTimeout(function(){clickBtn(['next','continue']);},500);return{status:'chal'};} return{status:'code'};} if(clickSendCodeExact())return{status:'send'}; return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error."); stopAutomation(); notifyListeners() }
                        "pass" -> { appendLog("🔑 Password filled."); currentState = FlowState.LOGIN_CLICK_SIGN_IN; loopTicks = 0; scheduleNextStep(700) }
                        "chal" -> { appendLog("🛡️ Username challenge filled."); loopTicks = 0; scheduleNextStep(2000) }
                        "send" -> { appendLog("📨 Clicked Send code."); loopTicks = 0; scheduleNextStep(3000) }
                        "code" -> { statusText = "● WAIT CODE"; appendLog("⏳ Code requested! Tap Paste & Submit."); waitingFor2faCode = false; isRunning = false; notifyListeners() }
                        "still_user" -> { currentState = FlowState.LOGIN_CLICK_NEXT; scheduleNextStep(900) }
                        else -> { heartbeatLog("⏳ Waiting next screen..."); scheduleNextStep(1500) }
                    }
                }
            }
            FlowState.LOGIN_CLICK_SIGN_IN -> {
                val sp = JSONObject.quote(savedPassword)
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(!p||!isVisible(p))return{status:'adv'}; if(!p.value||p.value.length===0){setReactVal(p,$sp);return{status:'refill'};} var b=document.querySelector('[data-testid=\"LoginForm_Login_Button\"]'); var c=(b&&isVisible(b)&&!b.disabled&&b.getAttribute('aria-disabled')!=='true')?clickAction(b):clickBtn(['log in','sign in','continue','next','submit','লগ ইন']); if(!c){var s=document.querySelector('button[type=\"submit\"]:not([disabled])');if(s&&isVisible(s))c=clickAction(s);} if(!c){pressEnter(p);return{status:'enter'};} return{status:'clicked'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error."); stopAutomation(); notifyListeners() }
                        "adv" -> { currentState = FlowState.LOGIN_WAIT_HOME; loopTicks = 0; scheduleNextStep(500) }
                        "refill" -> { appendLog("🔑 Refilling password..."); scheduleNextStep(800) }
                        "clicked" -> { heartbeatLog("🚀 Clicking Log in..."); currentState = FlowState.LOGIN_WAIT_HOME; scheduleNextStep(2500) }
                        else -> { heartbeatLog("⏳ Waiting Log in button..."); scheduleNextStep(1200) }
                    }
                }
            }
            FlowState.LOGIN_WAIT_HOME -> {
                if (getRawCookies().contains("auth_token=") || (wv.url ?: "").contains("/home")) {
                    appendLog("🎉 Login successful!"); extractCookiesNow(); start2faFlow(appCtx, saved2faPassword)
                } else {
                    evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(p&&isVisible(p))return{status:'pass'}; var ci=findCodeInput(); if(ci){var t=(document.body.innerText||'').toLowerCase(); if(t.indexOf('invalid')!==-1||t.indexOf('incorrect')!==-1||t.indexOf('wrong')!==-1)return{status:'bad'}; if(!ci.value||ci.value.length===0)return{status:'code'}; return{status:'proc'};} if(clickSendCodeExact())return{status:'send'}; return{status:'wait'}; })();") { obj ->
                        when (obj?.optString("status")) {
                            "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error."); stopAutomation(); notifyListeners() }
                            "pass" -> { currentState = FlowState.LOGIN_CLICK_SIGN_IN; scheduleNextStep(1000) }
                            "send" -> { appendLog("📨 Clicked Send code."); scheduleNextStep(3000) }
                            "bad" -> { statusText = "● BAD CODE"; appendLog("❌ Invalid code! Retry."); waitingFor2faCode = false; isRunning = false; notifyListeners() }
                            "code" -> { statusText = "● WAIT CODE"; appendLog("⏳ Code requested! Tap Paste & Submit."); waitingFor2faCode = false; isRunning = false; notifyListeners() }
                            "proc" -> { heartbeatLog("⏳ Verifying code..."); scheduleNextStep(2000) }
                            else -> { heartbeatLog("⏳ Waiting Login..."); scheduleNextStep(1800) }
                        }
                    }
                }
            }
            FlowState.TFA_CLICK_AUTH_APP -> {
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; if(clickBtn(['get started']))return{status:'gs'}; if(hasCantScan()||extractQr(false).found)return{status:'qr'}; if(findCodeInput())return{status:'code'}; var p=document.querySelector('input[type=\"password\"],input[name=\"password\"],input[name=\"current_password\"]'); if(p&&isVisible(p))return{status:'pass'}; if(clickSendCodeExact())return{status:'send'}; var cb=document.querySelector('input[type=\"checkbox\"]'); if(cb&&cb.checked)return{status:'ok'}; if(clickSmallText(['authentication app']))return{status:'ok'}; return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error on 2FA."); stopAutomation(); notifyListeners() }
                        "ok" -> { appendLog("✅ Clicked Authentication app."); currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED; loopTicks = 0; scheduleNextStep(2200) }
                        "send" -> { appendLog("📨 Clicked Send code."); currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED; loopTicks = 0; scheduleNextStep(3000) }
                        "pass", "code" -> { currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED; loopTicks = 0; scheduleNextStep(500) }
                        "gs" -> { appendLog("🚀 Clicked Get Started."); currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(2500) }
                        "qr" -> { currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(800) }
                        else -> { heartbeatLog("⏳ Finding Authentication app..."); scheduleNextStep(2000) }
                    }
                }
            }
            FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED -> {
                val sp = JSONObject.quote(saved2faPassword.ifEmpty { savedPassword })
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; if(clickBtn(['get started']))return{status:'gs'}; var p=document.querySelector('input[type=\"password\"],input[name=\"password\"],input[name=\"current_password\"]'); if(p&&isVisible(p)){if(!p.value||p.value.length===0){setReactVal(p,$sp);return{status:'pf'};} if(!clickBtn(['confirm','next','continue','verify','submit']))pressEnter(p); return{status:'ps'};} var ci=findCodeInput(); if(ci){var t=(document.body.innerText||'').toLowerCase(); if(t.indexOf('invalid')!==-1||t.indexOf('incorrect')!==-1||t.indexOf('wrong')!==-1)return{status:'bad'}; if(!ci.value||ci.value.length===0)return{status:'code'}; return{status:'proc'};} if(clickSendCodeExact())return{status:'send'}; if(hasCantScan()||extractQr(false).found)return{status:'qr'}; if(!document.querySelector('[role=\"dialog\"]'))clickSmallText(['authentication app']); return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error."); stopAutomation(); notifyListeners() }
                        "send" -> { appendLog("📨 Clicked Send code."); loopTicks = 0; scheduleNextStep(3000) }
                        "pf" -> { appendLog("🔑 2FA password filled."); scheduleNextStep(800) }
                        "ps" -> { heartbeatLog("🔑 2FA password submitted..."); scheduleNextStep(2000) }
                        "bad" -> { statusText = "● BAD CODE"; appendLog("❌ Invalid 2FA code!"); waitingFor2faCode = true; isRunning = false; notifyListeners() }
                        "code" -> { statusText = "● WAIT CODE"; appendLog("⏳ 2FA Code requested! Tap Paste & Submit."); waitingFor2faCode = true; isRunning = false; notifyListeners() }
                        "proc" -> { heartbeatLog("⏳ Submitting 2FA code..."); scheduleNextStep(2000) }
                        "gs" -> { appendLog("🚀 Clicked Get Started."); currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(2500) }
                        "qr" -> { currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(800) }
                        else -> { heartbeatLog("⏳ Waiting Password/Code/Get Started..."); scheduleNextStep(2000) }
                    }
                }
            }
            FlowState.TFA_WAIT_QR_OR_KEY -> {
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var o=document.querySelector('a[href*=\"otpauth://\"]'); if(o){var m=o.href.match(/secret=([A-Z2-7]{12,64})/i);if(m)return{status:'key',key:m[1].toUpperCase()};} if(!hasCantScan()){var c=document.querySelectorAll('span,div,code,p,strong,b');for(var i=0;i<c.length;i++){var cl=(c[i].innerText||'').trim().replace(/\\s+/g,'');if(/^[A-Z2-7]{16,32}$/.test(cl)&&c[i].children.length===0&&!/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(cl))return{status:'key',key:cl};}} var q=extractQr(true); if(q.found)return{status:'qr',dataUrl:q.dataUrl}; if(hasCantScan()){clickSmallText([\"can't scan the qr code\",\"can’t scan the qr code\",\"can't scan qr\",\"can't scan\"]);return{status:'cs'};} clickBtn(['get started']); return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; appendLog("⚠️ X Error on QR."); stopAutomation(); notifyListeners() }
                        "key" -> onSecretKeyFound(obj.optString("key"))
                        "qr" -> {
                            val du = obj.optString("dataUrl")
                            var sec = if (du.contains("base64,")) decodeSecretFromDataUrl(du) else ""
                            if (sec.isEmpty()) sec = decodeSecretFromWebViewScreen()
                            if (sec.isNotEmpty()) { appendLog("📸 QR scanned!"); onSecretKeyFound(sec) }
                            else { heartbeatLog("📸 Scanning QR..."); scheduleNextStep(1500) }
                        }
                        "cs" -> { heartbeatLog("🔗 Opening Secret Key..."); scheduleNextStep(1500) }
                        else -> { heartbeatLog("⏳ Waiting QR/Key..."); scheduleNextStep(1800) }
                    }
                }
            }
            FlowState.TFA_SUBMIT_TOTP -> {
                val totp = TotpHelper.generateTotp(extractedKey)
                if (totp.isEmpty()) { appendLog("❌ Invalid Key."); stopAutomation(); notifyListeners(); return }
                val st = JSONObject.quote(totp)
                evalJs("(function(){ $jsHelpers if(clickBtn(['done','got it','finish']))return{status:'done'}; if(is2faDone())return{status:'done'}; var inp=findTotpInput(); if(!inp){clickBtn(['next','continue']);return{status:'wait'};} setReactVal(inp,$st); setTimeout(function(){if(!clickBtn(['confirm','verify','next','continue','done','submit']))pressEnter(inp);},500); return{status:'sub'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "done" -> finish2faAndCopyCookies()
                        "sub" -> { appendLog("⚡ Submitted TOTP: $totp"); currentState = FlowState.TFA_WAIT_DONE; loopTicks = 0; scheduleNextStep(2800) }
                        else -> { heartbeatLog("⏳ Waiting TOTP box..."); scheduleNextStep(1500) }
                    }
                }
            }
            FlowState.TFA_WAIT_DONE -> {
                evalJs("(function(){ $jsHelpers if(clickBtn(['done','got it','finish','close']))return{status:'done'}; if(is2faDone())return{status:'done'}; var ti=findTotpInput(); if(ti){var d=document.querySelector('[role=\"dialog\"]');var dt=((d?d.innerText:document.body.innerText)||'').toLowerCase(); if(dt.indexOf('incorrect code')!==-1||dt.indexOf('invalid code')!==-1||dt.indexOf('wrong code')!==-1||dt.indexOf('please try again')!==-1||dt.indexOf('expired')!==-1)return{status:'retry'}; clickBtn(['confirm','verify','next','continue','submit']); return{status:'wait'};} return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "done" -> finish2faAndCopyCookies()
                        "retry" -> { appendLog("⚠️ TOTP retry..."); currentState = FlowState.TFA_SUBMIT_TOTP; scheduleNextStep(1000) }
                        else -> { heartbeatLog("⏳ Waiting 2FA done..."); scheduleNextStep(1800) }
                    }
                }
            }
            FlowState.IDLE -> stopAutomation()
        }
    }

    private fun finish2faAndCopyCookies() {
        completedCount++; statusText = "● COMPLETED"; appendLog("🎉 2FA Setup Completed!")
        extractCookiesNow()
        if (extractedCookies.isNotEmpty() && !autoCopiedCookies) {
            copyToClipboard("X Cookies", extractedCookies); appendLog("📋 Cookies auto-copied!"); autoCopiedCookies = true
        }
        stopAutomation(); notifyListeners()
    }

    private fun onSecretKeyFound(key: String) {
        extractedKey = key; appendLog("🔐 Secret Key: $key")
        if (!autoCopiedKey && key.isNotEmpty()) {
            copyToClipboard("2FA Key", key); appendLog("📋 2FA Key auto-copied!"); autoCopiedKey = true
        }
        notifyListeners()
        evalJs("(function(){ $jsHelpers clickBtn(['next','continue']); return{ok:true}; })();") {
            currentState = FlowState.TFA_SUBMIT_TOTP; loopTicks = 0; scheduleNextStep(2000)
        }
    }

    private fun decodeSecretFromDataUrl(du: String): String = try {
        val bytes = Base64.decode(du.substringAfter("base64,"), Base64.DEFAULT)
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return ""
        extractSecretFromQrText(decodeQrFromBitmap(bmp) ?: "")
    } catch (_: Exception) { "" }

    private fun decodeSecretFromWebViewScreen(): String {
        val wv = webView ?: return ""; if (wv.width <= 20 || wv.height <= 20) return ""
        return try {
            val bmp = Bitmap.createBitmap(wv.width, wv.height, Bitmap.Config.ARGB_8888)
            wv.draw(Canvas(bmp)); val qt = decodeQrFromBitmap(bmp) ?: ""; bmp.recycle()
            if (qt.isNotEmpty()) extractSecretFromQrText(qt) else ""
        } catch (_: Exception) { "" }
    }

    private fun decodeQrFromBitmap(bmp: Bitmap): String? = try {
        val w = bmp.width; val h = bmp.height; if (w <= 0 || h <= 0) null else {
            val px = IntArray(w * h); bmp.getPixels(px, 0, w, 0, 0, w, h)
            val src = RGBLuminanceSource(w, h, px)
            val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply { put(DecodeHintType.TRY_HARDER, true) }
            val rd = MultiFormatReader()
            try { rd.decode(BinaryBitmap(HybridBinarizer(src)), hints) } catch (_: Exception) { rd.decode(BinaryBitmap(HybridBinarizer(src.invert())), hints) }?.text
        }
    } catch (_: Exception) { null }

    private fun extractSecretFromQrText(qt: String): String {
        try {
            if (qt.contains("otpauth://", ignoreCase = true)) {
                val s = Uri.parse(qt).getQueryParameter("secret")
                if (!s.isNullOrBlank()) return s.trim().uppercase(Locale.US)
            }
        } catch (_: Exception) {}
        Regex("secret=([A-Z2-7]{12,64})", RegexOption.IGNORE_CASE).find(qt)?.let { return it.groupValues[1].uppercase(Locale.US) }
        val clean = qt.trim().uppercase(Locale.US)
        return if (Regex("^[A-Z2-7]{16,32}$").matches(clean)) clean else ""
    }

    private fun evalJs(script: String, cb: (JSONObject?) -> Unit) {
        val wv = webView ?: return cb(null)
        wv.evaluateJavascript(script) { raw ->
            if (raw == null || raw == "null") { cb(null); return@evaluateJavascript }
            try {
                cb(if (raw.startsWith("\"")) JSONObject(JSONTokener(raw).nextValue().toString()) else JSONObject(raw))
            } catch (_: Exception) { cb(null) }
        }
    }

    private fun getRawCookies(): String {
        val cm = CookieManager.getInstance(); cm.flush()
        return cm.getCookie("https://x.com") ?: ""
    }

    fun extractCookiesNow(): String {
        val raw = getRawCookies(); if (raw.isEmpty()) return extractedCookies
        val map = LinkedHashMap<String, String>()
        for (p in raw.split(";")) {
            val t = p.trim(); val eq = t.indexOf('=')
            if (eq > 0) {
                val k = t.substring(0, eq).trim(); val v = t.substring(eq + 1).trim()
                if (!blockedCookies.contains(k) && v.isNotEmpty()) map[k] = v
            }
        }
        val fmt = map.entries.joinToString("; ") { "${it.key}=${it.value}" }
        if (fmt.isNotEmpty()) { extractedCookies = fmt; appendLog("🍪 Extracted ${map.size} unique cookies."); notifyListeners() }
        return extractedCookies
    }

    fun saveFilesToDownloads(ctx: Context, manualKey: String) {
        extractCookiesNow()
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        var n = 0
        if (extractedCookies.isNotEmpty() && writeFile(ctx, "cookies_$ts.txt", extractedCookies)) n++
        val key = manualKey.trim().ifEmpty { extractedKey }
        if (key.isNotEmpty() && writeFile(ctx, "totp_key_$ts.txt", key)) n++
        if (n > 0) { appendLog("💾 Saved $n file(s) to Download/SahadTool/"); toast("Saved to Download/SahadTool/") }
        else toast("Nothing to save yet!")
    }

    private fun writeFile(ctx: Context, name: String, content: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val v = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name); put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/SahadTool")
            }
            ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v)?.let {
                ctx.contentResolver.openOutputStream(it)?.use { os -> os.write(content.toByteArray()) }; true
            } ?: false
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SahadTool")
            if (!dir.exists()) dir.mkdirs()
            FileOutputStream(File(dir, name)).use { it.write(content.toByteArray()) }; true
        }
    } catch (e: Exception) { appendLog("❌ Save error: ${e.message}"); false }

    fun copyToClipboard(label: String, text: String) {
        if (!::appCtx.isInitialized) return
        val cb = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text)); toast("$label copied!")
    }

    fun appendLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        logBuffer.append("[$time] $msg\n"); notifyListeners()
    }

    fun toast(msg: String) { if (::appCtx.isInitialized) handler.post { Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show() } }
}
'''

floating_service_kt = r'''package com.sahad.toolpro

import android.annotation.SuppressLint
import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*
import androidx.core.app.NotificationCompat

class FloatingToolService : Service() {
    companion object {
        var isServiceRunning = false
        private const val CH_ID = "sahad_tool_floating"
        const val ACTION_STOP = "com.sahad.toolpro.STOP_FLOATING"
        const val ACTION_HOST_WEBVIEW = "com.sahad.toolpro.HOST_WEBVIEW"
    }

    private lateinit var wm: WindowManager
    private lateinit var overlayView: View
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var ballLayout: FrameLayout
    private lateinit var bgWebHost: FrameLayout
    private lateinit var panelLayout: LinearLayout
    private lateinit var widgetHeader: LinearLayout
    private lateinit var tvWidgetStatus: TextView
    private lateinit var btnMin: Button
    private lateinit var btnClose: Button
    private lateinit var btnWTabLog: Button
    private lateinit var btnWTabWeb: Button
    private lateinit var wWebContainer: FrameLayout
    private lateinit var wLogScrollView: NoJumpScrollView
    private lateinit var wTvLog: TextView
    private lateinit var wEtEmail: EditText
    private lateinit var wEtUsername: EditText
    private lateinit var wEtPassword: EditText
    private lateinit var wBtnStart: Button
    private lateinit var wBtnStop: Button
    private lateinit var wBtnReset: Button
    private lateinit var wEtCode: EditText
    private lateinit var wBtnPasteSubmit: Button
    private lateinit var wBtnCopyKey: Button
    private lateinit var wBtnCopyCookies: Button

    private var isPanelOpen = false
    private var isWidgetWebTab = false
    private var lastLogLen = -1
    private val engineListener: () -> Unit = { syncFromEngine() }

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("InflateParams", "ClickableViewAccessibility")
    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        startFg()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlayView = LayoutInflater.from(this).inflate(R.layout.floating_overlay, null)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else { @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE }
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 260 }

        bindViews(); setupDrag(); setupActions()
        wm.addView(overlayView, params)
        ToolEngine.attachWebViewTo(this, bgWebHost)
        ToolEngine.addListener(engineListener)
        syncFromEngine()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopSelf()
            ACTION_HOST_WEBVIEW -> ToolEngine.attachWebViewTo(this, if (isPanelOpen && isWidgetWebTab) wWebContainer else bgWebHost)
        }
        return START_STICKY
    }

    private fun startFg() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CH_ID, "Sahad Bubble", NotificationManager.IMPORTANCE_LOW))
        }
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val spi = PendingIntent.getService(this, 1, Intent(this, FloatingToolService::class.java).apply { action = ACTION_STOP }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notif = NotificationCompat.Builder(this, CH_ID)
            .setContentTitle("Sahad Tool Pro Active").setContentText("Floating bubble & background service running")
            .setSmallIcon(R.mipmap.ic_launcher).setContentIntent(pi).addAction(0, "Stop Bubble", spi).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) startForeground(1001, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1001, notif)
    }

    private fun bindViews() {
        ballLayout = overlayView.findViewById(R.id.ballLayout); bgWebHost = overlayView.findViewById(R.id.bgWebHost)
        panelLayout = overlayView.findViewById(R.id.panelLayout); widgetHeader = overlayView.findViewById(R.id.widgetHeader)
        tvWidgetStatus = overlayView.findViewById(R.id.tvWidgetStatus); btnMin = overlayView.findViewById(R.id.btnMinimizeWidget)
        btnClose = overlayView.findViewById(R.id.btnCloseWidget); btnWTabLog = overlayView.findViewById(R.id.btnWTabLog)
        btnWTabWeb = overlayView.findViewById(R.id.btnWTabWeb); wWebContainer = overlayView.findViewById(R.id.wWebContainer)
        wLogScrollView = overlayView.findViewById(R.id.wLogScrollView); wTvLog = overlayView.findViewById(R.id.wTvLog)
        wEtEmail = overlayView.findViewById(R.id.wEtEmail); wEtUsername = overlayView.findViewById(R.id.wEtUsername)
        wEtPassword = overlayView.findViewById(R.id.wEtPassword); wBtnStart = overlayView.findViewById(R.id.wBtnStart)
        wBtnStop = overlayView.findViewById(R.id.wBtnStop); wBtnReset = overlayView.findViewById(R.id.wBtnReset)
        wEtCode = overlayView.findViewById(R.id.wEtCode); wBtnPasteSubmit = overlayView.findViewById(R.id.wBtnPasteSubmit)
        wBtnCopyKey = overlayView.findViewById(R.id.wBtnCopyKey); wBtnCopyCookies = overlayView.findViewById(R.id.wBtnCopyCookies)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupDrag() {
        var ix = 0; var iy = 0; var tx = 0f; var ty = 0f; var mv = false
        ballLayout.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { ix = params.x; iy = params.y; tx = e.rawX; ty = e.rawY; mv = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - tx).toInt(); val dy = (e.rawY - ty).toInt()
                    if (kotlin.math.abs(dx) > 8 || kotlin.math.abs(dy) > 8) mv = true
                    params.x = ix + dx; params.y = iy + dy; wm.updateViewLayout(overlayView, params); true
                }
                MotionEvent.ACTION_UP -> { if (!mv) openPanel(); true }
                else -> false
            }
        }
        widgetHeader.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { ix = params.x; iy = params.y; tx = e.rawX; ty = e.rawY; true }
                MotionEvent.ACTION_MOVE -> { params.x = ix + (e.rawX - tx).toInt(); params.y = iy + (e.rawY - ty).toInt(); wm.updateViewLayout(overlayView, params); true }
                else -> false
            }
        }
        wLogScrollView.setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }
    }

    private fun openPanel() {
        isPanelOpen = true; ballLayout.visibility = View.GONE; panelLayout.visibility = View.VISIBLE
        params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        wm.updateViewLayout(overlayView, params)
        showWidgetLogTab()
        if (wEtEmail.text.isNullOrEmpty() && ToolEngine.savedEmail.isNotEmpty()) wEtEmail.setText(ToolEngine.savedEmail)
        if (wEtUsername.text.isNullOrEmpty() && ToolEngine.savedUsername.isNotEmpty()) wEtUsername.setText(ToolEngine.savedUsername)
        if (wEtPassword.text.isNullOrEmpty() && ToolEngine.savedPassword.isNotEmpty()) wEtPassword.setText(ToolEngine.savedPassword)
        syncFromEngine()
    }

    private fun minimizeToBall() {
        isPanelOpen = false; panelLayout.visibility = View.GONE; ballLayout.visibility = View.VISIBLE
        params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        wm.updateViewLayout(overlayView, params)
        ToolEngine.attachWebViewTo(this, bgWebHost)
    }

    private fun showWidgetLogTab() {
        isWidgetWebTab = false; wLogScrollView.bringToFront()
        btnWTabLog.setBackgroundResource(R.drawable.btn_primary); btnWTabLog.setTextColor(Color.WHITE)
        btnWTabWeb.setBackgroundResource(R.drawable.btn_dark); btnWTabWeb.setTextColor(Color.parseColor("#D1D5DB"))
        ToolEngine.attachWebViewTo(this, bgWebHost)
    }

    private fun showWidgetWebTab() {
        isWidgetWebTab = true; ToolEngine.attachWebViewTo(this, wWebContainer); wWebContainer.bringToFront()
        btnWTabWeb.setBackgroundResource(R.drawable.btn_primary); btnWTabWeb.setTextColor(Color.WHITE)
        btnWTabLog.setBackgroundResource(R.drawable.btn_dark); btnWTabLog.setTextColor(Color.parseColor("#D1D5DB"))
    }

    private fun setupActions() {
        btnMin.setOnClickListener { minimizeToBall() }
        btnClose.setOnClickListener { stopSelf() }
        btnWTabLog.setOnClickListener { showWidgetLogTab() }
        btnWTabWeb.setOnClickListener { showWidgetWebTab() }
        wBtnStart.setOnClickListener { ToolEngine.startLogin(this, wEtEmail.text.toString(), wEtUsername.text.toString(), wEtPassword.text.toString()) }
        wBtnStop.setOnClickListener { ToolEngine.stopByUser() }
        wBtnReset.setOnClickListener { ToolEngine.resetSession(this); wEtCode.setText("") }
        wBtnPasteSubmit.setOnClickListener { ToolEngine.submitCode(this, wEtCode.text.toString()) { wEtCode.setText("") } }
        wBtnCopyKey.setOnClickListener { if (ToolEngine.extractedKey.isNotEmpty()) ToolEngine.copyToClipboard("2FA Key", ToolEngine.extractedKey) else ToolEngine.toast("No Key yet") }
        wBtnCopyCookies.setOnClickListener { ToolEngine.extractCookiesNow(); if (ToolEngine.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("X Cookies", ToolEngine.extractedCookies) else ToolEngine.toast("No cookies yet") }
    }

    private fun syncFromEngine() {
        tvWidgetStatus.text = "Sahad ${ToolEngine.statusText}"
        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) { lastLogLen = fl.length; wTvLog.text = fl.ifEmpty { "Ready." } }
    }

    override fun onDestroy() {
        isServiceRunning = false; ToolEngine.removeListener(engineListener)
        try { wm.removeView(overlayView) } catch (_: Exception) {}
        super.onDestroy()
    }
}
'''

main_activity_kt = r'''package com.sahad.toolpro

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.text.InputType
import android.view.WindowManager
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var tvHeader: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var tvDoneCount: TextView
    private lateinit var btnToggleFloating: Button
    private lateinit var btnTabTool: Button
    private lateinit var btnTabWebView: Button
    private lateinit var toolTabContainer: FrameLayout
    private lateinit var webViewTabContainer: FrameLayout
    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnTogglePass: Button
    private lateinit var btnStartLogin: Button
    private lateinit var btnStop: Button
    private lateinit var btnClearSession: Button
    private lateinit var logScrollView: NoJumpScrollView
    private lateinit var tvLog: TextView
    private lateinit var etVerifCode: EditText
    private lateinit var btnSubmitCode: Button
    private lateinit var et2faPassword: EditText
    private lateinit var btnStart2fa: Button
    private lateinit var etSecretKey: EditText
    private lateinit var btnGenTotp: Button
    private lateinit var tvTotpKeyDisplay: TextView
    private lateinit var tvLiveTotp: TextView
    private lateinit var btnCopyKey: Button
    private lateinit var tvCookiesDisplay: TextView
    private lateinit var btnCopyCookies: Button
    private lateinit var btnSaveFile: Button

    private var isWebViewTabActive = false
    private var passVisible = false
    private var lastLogLen = -1
    private val totpHandler = Handler(Looper.getMainLooper())
    private val totpTicker = object : Runnable {
        override fun run() { updateLiveTotpBadge(); totpHandler.postDelayed(this, 1000) }
    }
    private val engineListener: () -> Unit = { syncFromEngine() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)
        bindViews(); applyHeaderGradient(); setupListeners()
        ToolEngine.ensureWebView(this)
        if (!FloatingToolService.isServiceRunning) ToolEngine.attachWebViewTo(this, webViewTabContainer)
        showToolTab(); ToolEngine.addListener(engineListener); syncFromEngine()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isWebViewTabActive) showToolTab() else { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
            }
        })
    }

    override fun onResume() {
        super.onResume(); updateFloatingBtn(); syncFromEngine(); totpHandler.post(totpTicker)
        if (isWebViewTabActive || !FloatingToolService.isServiceRunning) ToolEngine.attachWebViewTo(this, webViewTabContainer)
    }

    override fun onPause() {
        super.onPause(); totpHandler.removeCallbacks(totpTicker)
        if (FloatingToolService.isServiceRunning) startService(Intent(this, FloatingToolService::class.java).apply { action = FloatingToolService.ACTION_HOST_WEBVIEW })
    }

    private fun bindViews() {
        tvHeader = findViewById(R.id.tvHeader); tvStatusBadge = findViewById(R.id.tvStatusBadge)
        tvDoneCount = findViewById(R.id.tvDoneCount); btnToggleFloating = findViewById(R.id.btnToggleFloating)
        btnTabTool = findViewById(R.id.btnTabTool); btnTabWebView = findViewById(R.id.btnTabWebView)
        toolTabContainer = findViewById(R.id.toolTabContainer); webViewTabContainer = findViewById(R.id.webViewTabContainer)
        etEmail = findViewById(R.id.etEmail); etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword); btnTogglePass = findViewById(R.id.btnTogglePass)
        btnStartLogin = findViewById(R.id.btnStartLogin); btnStop = findViewById(R.id.btnStop)
        btnClearSession = findViewById(R.id.btnClearSession); logScrollView = findViewById(R.id.logScrollView)
        tvLog = findViewById(R.id.tvLog); etVerifCode = findViewById(R.id.etVerifCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode); et2faPassword = findViewById(R.id.et2faPassword)
        btnStart2fa = findViewById(R.id.btnStart2fa); etSecretKey = findViewById(R.id.etSecretKey)
        btnGenTotp = findViewById(R.id.btnGenTotp); tvTotpKeyDisplay = findViewById(R.id.tvTotpKeyDisplay)
        tvLiveTotp = findViewById(R.id.tvLiveTotp); btnCopyKey = findViewById(R.id.btnCopyKey)
        tvCookiesDisplay = findViewById(R.id.tvCookiesDisplay); btnCopyCookies = findViewById(R.id.btnCopyCookies)
        btnSaveFile = findViewById(R.id.btnSaveFile)
    }

    private fun applyHeaderGradient() {
        tvHeader.post {
            val w = tvHeader.paint.measureText(tvHeader.text.toString())
            tvHeader.paint.shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#34D399"), Color.parseColor("#FBBF24")), null, Shader.TileMode.CLAMP)
            tvHeader.invalidate()
        }
    }

    private fun showToolTab() {
        isWebViewTabActive = false; toolTabContainer.bringToFront()
        btnTabTool.setBackgroundResource(R.drawable.btn_primary); btnTabTool.setTextColor(Color.WHITE)
        btnTabWebView.setBackgroundResource(R.drawable.btn_dark); btnTabWebView.setTextColor(Color.parseColor("#D1D5DB"))
        if (FloatingToolService.isServiceRunning) startService(Intent(this, FloatingToolService::class.java).apply { action = FloatingToolService.ACTION_HOST_WEBVIEW })
    }

    private fun showWebViewTab() {
        isWebViewTabActive = true; ToolEngine.attachWebViewTo(this, webViewTabContainer); webViewTabContainer.bringToFront()
        btnTabWebView.setBackgroundResource(R.drawable.btn_primary); btnTabWebView.setTextColor(Color.WHITE)
        btnTabTool.setBackgroundResource(R.drawable.btn_dark); btnTabTool.setTextColor(Color.parseColor("#D1D5DB"))
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupListeners() {
        btnTabTool.setOnClickListener { showToolTab() }; btnTabWebView.setOnClickListener { showWebViewTab() }
        logScrollView.setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }
        btnTogglePass.setOnClickListener {
            passVisible = !passVisible; val s = etPassword.selectionEnd
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or (if (passVisible) InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD else InputType.TYPE_TEXT_VARIATION_PASSWORD)
            btnTogglePass.text = if (passVisible) "🙈" else "👁️"
            if (s >= 0) etPassword.setSelection(s.coerceAtMost(etPassword.text.length))
        }
        btnToggleFloating.setOnClickListener {
            if (FloatingToolService.isServiceRunning) {
                stopService(Intent(this, FloatingToolService::class.java))
                btnToggleFloating.postDelayed({ updateFloatingBtn() }, 200)
                if (!isWebViewTabActive) ToolEngine.attachWebViewTo(this, webViewTabContainer)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                    Toast.makeText(this, "অনুগ্রহ করে 'Display over other apps' পারমিশন দিন!", Toast.LENGTH_LONG).show()
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))); return@setOnClickListener
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
                }
                val i = Intent(this, FloatingToolService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                btnToggleFloating.postDelayed({ updateFloatingBtn() }, 300)
            }
        }
        btnStartLogin.setOnClickListener { ToolEngine.startLogin(this, etEmail.text.toString(), etUsername.text.toString(), etPassword.text.toString()) }
        btnStop.setOnClickListener { ToolEngine.stopByUser() }
        btnClearSession.setOnClickListener { ToolEngine.resetSession(this); etVerifCode.setText(""); etSecretKey.setText("") }
        btnSubmitCode.setOnClickListener { ToolEngine.submitCode(this, etVerifCode.text.toString()) { etVerifCode.setText("") } }
        btnStart2fa.setOnClickListener { ToolEngine.start2faFlow(this, et2faPassword.text.toString()) }
        btnGenTotp.setOnClickListener { ToolEngine.generateAndSubmitTotp(this, etSecretKey.text.toString()) }
        btnCopyKey.setOnClickListener {
            val k = ToolEngine.extractedKey.ifEmpty { etSecretKey.text.toString().trim() }
            if (k.isNotEmpty()) ToolEngine.copyToClipboard("2FA Key", k) else Toast.makeText(this, "No Key", Toast.LENGTH_SHORT).show()
        }
        btnCopyCookies.setOnClickListener {
            ToolEngine.extractCookiesNow()
            if (ToolEngine.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("X Cookies", ToolEngine.extractedCookies) else Toast.makeText(this, "No cookies", Toast.LENGTH_SHORT).show()
        }
        btnSaveFile.setOnClickListener { ToolEngine.saveFilesToDownloads(this, etSecretKey.text.toString()) }
    }

    private fun updateFloatingBtn() {
        btnToggleFloating.text = if (FloatingToolService.isServiceRunning) "🎈 Bubble: ON" else "🎈 Bubble: OFF"
        btnToggleFloating.setBackgroundResource(if (FloatingToolService.isServiceRunning) R.drawable.btn_green else R.drawable.btn_dark)
    }

    private fun updateLiveTotpBadge() {
        val k = etSecretKey.text.toString().trim().ifEmpty { ToolEngine.extractedKey }
        if (k.isNotEmpty()) {
            val c = TotpHelper.generateTotp(k); val s = 30 - ((System.currentTimeMillis() / 1000L) % 30)
            if (c.isNotEmpty()) { tvLiveTotp.text = "⚡ ${c.substring(0, 3)} ${c.substring(3)} (${s}s)"; return }
        }
        tvLiveTotp.text = "⚡ --"
    }

    private fun syncFromEngine() {
        tvStatusBadge.text = ToolEngine.statusText
        val clr = when {
            ToolEngine.statusText.contains("COMPLETED") -> "#34D399"
            ToolEngine.statusText.contains("RUNNING") || ToolEngine.statusText.contains("2FA") -> "#38BDF8"
            ToolEngine.statusText.contains("WAIT") -> "#FBBF24"
            ToolEngine.statusText.contains("ERROR") || ToolEngine.statusText.contains("BAD") -> "#F87171"
            else -> "#9CA3AF"
        }
        tvStatusBadge.setTextColor(Color.parseColor(clr))
        tvDoneCount.text = "Done: ${ToolEngine.completedCount}"
        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) { lastLogLen = fl.length; tvLog.text = fl.ifEmpty { "Ready." } }
        if (ToolEngine.extractedKey.isNotEmpty()) {
            tvTotpKeyDisplay.text = ToolEngine.extractedKey
            if (etSecretKey.text.toString().trim() != ToolEngine.extractedKey) etSecretKey.setText(ToolEngine.extractedKey)
        } else tvTotpKeyDisplay.text = "Not extracted yet"
        tvCookiesDisplay.text = ToolEngine.extractedCookies.ifEmpty { "No cookies extracted yet" }
        updateLiveTotpBadge()
    }

    override fun onDestroy() { ToolEngine.removeListener(engineListener); super.onDestroy() }
}
'''

files = {
    os.path.join(res_dir, "AndroidManifest.xml"): manifest_xml,
    os.path.join(res_dir, "res/drawable/ball_bg.xml"): ball_bg_xml,
    os.path.join(res_dir, "res/drawable/badge_bg.xml"): badge_bg_xml,
    os.path.join(res_dir, "res/layout/floating_overlay.xml"): overlay_xml,
    os.path.join(res_dir, "res/layout/activity_main.xml"): activity_main_xml,
    os.path.join(java_dir, "ToolEngine.kt"): tool_engine_kt,
    os.path.join(java_dir, "FloatingToolService.kt"): floating_service_kt,
    os.path.join(java_dir, "MainActivity.kt"): main_activity_kt,
}

for p, c in files.items():
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        f.write(c)

print("✅ Floating Bubble Widget + Background Service + Premium UI updated!")
