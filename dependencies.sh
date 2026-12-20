# Pinned libraries for on-device Android pairing. No network access at build time
# when the verified artifacts are already cached in build/deps.
fetch_dependency(){
  local file="build/deps/$1" hash="$2" url="$3"
  if [[ ! -f "$file" ]]; then curl --fail --location --silent --show-error "$url" -o "$file"; fi
  echo "$hash  $file" | shasum -a 256 -c -
}
mkdir -p build/deps
fetch_dependency adb.aar e6fcb495a20a507ca4a125afc9c554e838a84b3a15fbcc29f7deafd0f88bbb58 https://jitpack.io/com/github/MuntashirAkon/libadb-android/3.1.1/libadb-android-3.1.1.aar
fetch_dependency spake.aar 8798fb6c04b5d53a6307ed9481e9afe563227abd4e8b9e917c8514fa850071bb https://jitpack.io/com/github/MuntashirAkon/spake2-java/spake2-android/2.2.1/spake2-android-2.2.1.aar
fetch_dependency bc.jar 0ef9c4d9536719aaa1c92a7c694d87981fa9d4d64dd9479cc322a08aebbc651e https://repo.maven.apache.org/maven2/org/bouncycastle/bcprov-jdk15to18/1.81/bcprov-jdk15to18-1.81.jar
fetch_dependency tls.aar 551ae4e301c571760d1791e647db6ed1dcb10d34dcae7aa12b67f220f2ce98d1 https://repo.maven.apache.org/maven2/org/conscrypt/conscrypt-android/2.5.3/conscrypt-android-2.5.3.aar
for dep in adb tls spake; do
  unzip -p "build/deps/$dep.aar" classes.jar > "build/deps/$dep.jar"
  if [[ "$dep" != adb ]]; then
    unzip -qo "build/deps/$dep.aar" 'jni/*/*.so' -d "$out"
  fi
done
mv "$out/jni" "$out/lib"
fetch_dependency dex-tool.bin 58366f77067207c39a17d469de7b05701d2877212a9c55201bcb0af43e59e903 https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.7.18/r8-8.7.18.jar
