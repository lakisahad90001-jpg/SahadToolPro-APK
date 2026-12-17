import os, struct, zlib

base = os.path.expanduser("~/SahadToolAPK/app/src/main")

def make_hacker_png(size=192):
    rows = []
    cx, cy = size / 2.0, size / 2.0
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            dx, dy = abs(x - cx), abs(y - cy)
            dist = (dx*dx + dy*dy) ** 0.5
            if dist < size * 0.18:
                r, g, b, a = 255, 30, 66, 255      # Crimson core
            elif dist < size * 0.28:
                r, g, b, a = 16, 185, 129, 255    # Matrix green ring
            elif dist < size * 0.37:
                r, g, b, a = 239, 68, 68, 255     # Red outer ring
            else:
                r, g, b, a = 4, 6, 13, 255        # Deep hacker black
            row.extend([r, g, b, a])
        rows.append(bytes(row))
    raw = b"".join(rows)
    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)
    ihdr = struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")

manifest = r'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission
        android:name="android.permission.WRITE_EXTERNAL_STORAGE"
        android:maxSdkVersion="28" />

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
                <action android:name="android:intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
'''

# Wait: fix action name cleanly in manifest:
manifest = manifest.replace("android:intent.action.MAIN", "android.intent.action.MAIN")

ic_bg = r'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#04060D"
        android:pathData="M0,0h108v108h-108z" />
    <path
        android:strokeColor="#0D1B2A"
        android:strokeWidth="0.8"
        android:pathData="M0,27 H108 M0,54 H108 M0,81 H108 M27,0 V108 M54,0 V108 M81,0 V108" />
</vector>
'''

ic_fg = r'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- Outer Crimson Cyber Shield -->
    <path
        android:fillColor="#0B0F19"
        android:strokeColor="#FF1E42"
        android:strokeWidth="2.8"
        android:pathData="M54,23 L79,34 V59 L54,84 L29,59 V34 Z" />
    <!-- Inner Matrix Green Cowl -->
    <path
        android:fillColor="#05080F"
        android:strokeColor="#10B981"
        android:strokeWidth="1.8"
        android:pathData="M54,28 L74,37 V58 L54,78 L34,58 V37 Z" />
    <!-- Cyber Skull Mask -->
    <path
        android:fillColor="#111827"
        android:strokeColor="#E5E7EB"
        android:strokeWidth="1.5"
        android:pathData="M54,34 L67,42 L64,61 L58,71 L50,71 L44,61 L41,42 Z" />
    <!-- Forehead X Scar -->
    <path
        android:strokeColor="#FF1E42"
        android:strokeWidth="2.0"
        android:pathData="M50,39 L58,44 M58,39 L50,44" />
    <!-- Fierce Glowing Red Eyes -->
    <path
        android:fillColor="#FF1E42"
        android:pathData="M44,47 L52,50.5 L45.5,53.5 Z" />
    <path
        android:fillColor="#FF1E42"
        android:pathData="M64,47 L56,50.5 L62.5,53.5 Z" />
    <!-- Cyber Green Nose -->
    <path
        android:fillColor="#10B981"
        android:pathData="M54,53 L56,58 L52,58 Z" />
    <!-- Neon Green Teeth Grille -->
    <path
        android:strokeColor="#10B981"
        android:strokeWidth="2.0"
        android:pathData="M48,62 V68 M51,62 V68 M54,62 V68 M57,62 V68 M60,62 V68" />
    <path
        android:strokeColor="#05080F"
        android:strokeWidth="1.2"
        android:pathData="M46,65 H62" />
</vector>
'''

adaptive_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
'''

text_files = {
    "AndroidManifest.xml": manifest,
    "res/drawable/ic_launcher_background.xml": ic_bg,
    "res/drawable/ic_launcher_foreground.xml": ic_fg,
    "res/mipmap-anydpi-v26/ic_launcher.xml": adaptive_xml,
    "res/mipmap-anydpi-v26/ic_launcher_round.xml": adaptive_xml,
}

for rel, content in text_files.items():
    p = os.path.join(base, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        f.write(content)

png_data = make_hacker_png(192)
for mip in ["res/mipmap-xxxhdpi/ic_launcher.png", "res/mipmap-xxxhdpi/ic_launcher_round.png"]:
    p = os.path.join(base, mip)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "wb") as f:
        f.write(png_data)

print("✅ Hacker Skull Logo + Split Screen Fix Applied!")
