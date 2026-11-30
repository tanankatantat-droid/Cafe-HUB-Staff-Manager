CAFE HUB – STAFF MANAGER (Android Studio project)
===================================================

இது ஒரே Android போனில் Offline-ஆக இயங்கும் வகையில் உருவாக்கப்பட்ட ஆரம்ப Android project.

உள்ள வசதிகள்:
- முதல் முறை Admin username/password அமைத்தல்
- 3 ஆரம்ப ஊழியர்கள் (பெயர் மற்றும் சம்பளத்தை மாற்றலாம்)
- Full Day / Half Day / Absent attendance
- தினசரி வருகை பதிவு
- சம்பளப் பணம் கொடுத்ததை பதிவு செய்தல்
- Employee-wise earned / paid / pending report
- SQLite local database; internet தேவையில்லை

APK உருவாக்க:
1. கணினியில் Android Studio நிறுவவும்.
2. இந்த ZIP-ஐ Extract செய்து CafeHubAndroid folder-ஐ Android Studio-வில் Open செய்யவும்.
3. Gradle sync முடிந்ததும் Build > Build Bundle(s) / APK(s) > Build APK(s) தேர்வு செய்யவும்.
4. APK: app/build/outputs/apk/debug/app-debug.apk

முக்கியம்:
- இங்கு Android SDK/Gradle build சூழல் இல்லாததால் APK binary உருவாக்கப்படவில்லை; இது Android Studio-வில் build செய்யக்கூடிய project source.
- App data இந்த போனிலேயே சேமிக்கப்படும். App uninstall/data clear செய்தால் தரவு அழியலாம்; அடிக்கடி பாதுகாப்பான backup வைத்துக்கொள்ளவும்.
- இது ஆரம்ப version. Production பயன்பாட்டுக்கு முன் build செய்து உண்மையான போனில் சோதிக்கவும்.


மொபைல் போனிலிருந்து Cloud Build (கணினி இல்லாமல்):
1. GitHub.com-ல் account உருவாக்கி புதிய repository உருவாக்கவும்.
2. ZIP-ஐ extract செய்து உள்ள கோப்புகளை repository-க்கு upload செய்யவும். மறைக்கப்பட்ட .github folder-உம் upload ஆக வேண்டும்.
3. Repository-யில் Actions tab திறந்து "Build Cafe HUB APK" workflow-ஐ தேர்வு செய்து Run workflow அழுத்தவும்.
4. Build வெற்றி பெற்றதும் அந்த run-இன் Artifacts பகுதியில் Cafe-HUB-debug-APK ZIP-ஐ download செய்யவும்.
5. ZIP-ஐ extract செய்து app-debug.apk-ஐ Android போனில் install செய்யவும்.

குறிப்பு: GitHub account தேவை. இந்த workflow cloud-ல் APK உருவாக்க முயற்சிக்கும்; build வெற்றிக்கு உத்தரவாதம் இல்லை. Android Studio-வில் சோதனை செய்யப்படாத ஆரம்ப project.
