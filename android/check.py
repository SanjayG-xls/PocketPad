"""Verify the APK contains the current shared UI, native classes and notices."""
import hashlib
import json
import xml.etree.ElementTree as ET
from pathlib import Path
import zipfile

root=Path(__file__).resolve().parents[1]
manifest=ET.parse(root/'android/app/src/main/AndroidManifest.xml').getroot()
android=json.loads((root/'update.json').read_text(encoding='utf-8'))['android']
assert android['versionCode']==int(manifest.get('{http://schemas.android.com/apk/res/android}versionCode'))
assert android['version']==manifest.get('{http://schemas.android.com/apk/res/android}versionName')
with zipfile.ZipFile(root/'PocketPad-Android.apk') as apk:
    assert apk.testzip() is None
    for file in ['index.html','app.js','style.css','experience.js','experience.css','remote.js','remote.css','presets.json']:
        assert apk.read('assets/controller/'+file)==(root/'web'/file).read_bytes(),f'Stale bundled UI: {file}'
    assert apk.read('classes.dex').startswith(b'dex\n')
    assert b'GamepadReport' in apk.read('classes.dex') and b'AppUpdates' in apk.read('classes.dex')
    assert 'resources.arsc' in apk.namelist()
    assert 'AndroidManifest.xml' in apk.namelist()
    assert 'assets/licenses/ZXing-LICENSE.txt' in apk.namelist()
    assert 'assets/licenses/ZXing-NOTICE.txt' in apk.namelist()
print('PASS: APK integrity, current controller UI, DEX bytecode, Android resources and QR library notices.')
print('SHA-256:',hashlib.sha256((root/'PocketPad-Android.apk').read_bytes()).hexdigest())
