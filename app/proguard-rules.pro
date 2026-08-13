# Dotline — ProGuard / R8 rules
#
# The game is fully self-contained (no reflection-based serialization, no
# networking, no third-party SDKs), so the defaults from
# proguard-android-optimize.txt + R8 full mode are enough to shrink it safely.

# Keep Compose tooling-friendly line numbers for crash readability.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Compose handles its own keep rules via the AndroidX consumer rules.
# Nothing else needs to be kept.
