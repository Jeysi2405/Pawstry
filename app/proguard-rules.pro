# Keep updater classes
-keep class com.jeysi.pawstry.updater.** { *; }

# Keep enum names & values() / valueOf() used in SharedPreferences and JSON persistence
-keepclassmembers enum com.jeysi.pawstry.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
