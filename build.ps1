$ErrorActionPreference="Stop"
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
$sdk="$env:LOCALAPPDATA/Android/Sdk"
$b="$sdk/build-tools/36.0.0"
$jar="$sdk/platforms/android-36.1/android.jar"
$jdk=((java -XshowSettings:properties -version 2>&1 | Select-String 'java.home =').ToString() -split ' = ')[1].Trim()
$env:JAVA_HOME=$jdk
New-Item -Force -ItemType Directory build/res/drawable,build/classes,build/assets | Out-Null
Copy-Item packs/navidad/camera.png build/res/drawable/logo.png
Copy-Item packs/* build/assets -Recurse -Force
Copy-Item LICENSE-lucide build/assets
javac -encoding UTF-8 --release 11 -classpath $jar -d build/classes Main.java Updates.java Artwork.java Honor.java
& "$jdk/bin/jar" cf build/src.jar -C build/classes .
& "$b/d8.bat" --min-api 26 --lib $jar --output build build/src.jar
& "$b/aapt.exe" package -f -M AndroidManifest.xml -I $jar -S build/res -A build/assets -F build/raw.apk
Push-Location build
try { & "$b/aapt.exe" add raw.apk classes.dex } finally { Pop-Location }
& "$b/zipalign.exe" -f 4 build/raw.apk build/aligned.apk
if(!(Test-Path build/local.jks)){
 $env:THEME_PASS=[guid]::NewGuid().ToString()
 Set-Content build/local.pass $env:THEME_PASS -Encoding ascii
 & "$jdk/bin/keytool" -genkeypair -keystore build/local.jks -storepass:env THEME_PASS -alias local -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Themes Local"
}
& "$b/apksigner.bat" sign --ks build/local.jks --ks-pass file:build/local.pass --out build/Themes.apk build/aligned.apk
& "$b/apksigner.bat" verify --verbose build/Themes.apk

