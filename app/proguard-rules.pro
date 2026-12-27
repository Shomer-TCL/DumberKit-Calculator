# Customization screen: its themes keep the launcher icon color (theme/ShomerThemeList.kt)
-keepclassmembers class org.fossify.commons.activities.CustomizationActivity {
    private java.util.LinkedHashMap predefinedThemes;
    private int curAppIconColor;
}
