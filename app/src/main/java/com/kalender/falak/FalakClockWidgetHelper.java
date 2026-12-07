package com.kalender.falak;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

public class FalakClockWidgetHelper {

    private static Bitmap buildPillBitmap(Context context, int fillColor) {
        try {
            float density = Math.min(2.0f, context.getResources().getDisplayMetrics().density);
            int w = Math.max(48, Math.round(52 * density));
            int h = Math.max(24, Math.round(24 * density));
            float r = 7f * density;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStyle(Paint.Style.FILL);
            p.setColor(fillColor);
            c.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int contrastTextColor(int bgColor) {
        double lum = (0.299 * Color.red(bgColor) + 0.587 * Color.green(bgColor) + 0.114 * Color.blue(bgColor)) / 255.0;
        return lum > 0.56 ? Color.parseColor("#0A261E") : Color.WHITE;
    }

    public static void updateClockWidget(Context context, AppWidgetManager mgr, int appWidgetId, boolean isCompact) {
        if (context == null || mgr == null) return;
        SharedPreferences prefs = context.getSharedPreferences(FalakWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(FalakWidgetProvider.KEY_PAYLOAD, null);

        double latDeg = -(6.0 + 44.0 / 60.0);
        double lonDeg = 111.0 + 40.0 / 60.0;
        int tz = 7;
        String zonaStr = "WIB";
        boolean isWis = false;
        double korTotalHours = 0.0;
        int hijriCorr = 0;
        double hSubuh = -19.0;
        double hMaghrib = -(1.0 + 13.0 / 60.0);
        double hIsya = -18.0;
        int ihtSub = 120, ihtDzu = 120, ihtAsh = 120, ihtMag = 120, ihtIsy = 120;
        JSONArray daysArr = null;
        JSONObject rootJson = null;
        JSONObject styleObj = null;

        if (raw != null && !raw.isEmpty()) {
            try {
                rootJson = new JSONObject(raw);
                latDeg = rootJson.optDouble("latDeg", latDeg);
                lonDeg = rootJson.optDouble("lonDeg", lonDeg);
                tz = rootJson.optInt("tz", tz);
                zonaStr = rootJson.optString("zonaStr", tz == 7 ? "WIB" : (tz == 8 ? "WITA" : "WIT"));
                isWis = "wis".equals(rootJson.optString("mode", "zona"));
                korTotalHours = rootJson.optDouble("korTotalHours", 0.0);
                hijriCorr = rootJson.optInt("hijriCorr", 0);
                hSubuh = rootJson.optDouble("hSubuh", hSubuh);
                hMaghrib = rootJson.optDouble("hMaghrib", hMaghrib);
                hIsya = rootJson.optDouble("hIsya", hIsya);
                ihtSub = rootJson.optInt("ihtSub", 120);
                ihtDzu = rootJson.optInt("ihtDzu", 120);
                ihtAsh = rootJson.optInt("ihtAsh", 120);
                ihtMag = rootJson.optInt("ihtMag", 120);
                ihtIsy = rootJson.optInt("ihtIsy", 120);
                daysArr = rootJson.optJSONArray("days");
                JSONObject stylesMap = rootJson.optJSONObject("widgetStyles");
                if (stylesMap != null) {
                    styleObj = stylesMap.optJSONObject(isCompact ? "compact" : "center");
                }
                if (styleObj == null) {
                    styleObj = rootJson.optJSONObject("widgetStyle");
                }
            } catch (Exception ignored) {
            }
        }

        int bgColor = Color.parseColor("#0A261E");
        int opacityPct = 78;
        int radiusDp = 20;
        boolean borderOn = true;
        int borderColor = Color.parseColor("#EAC676");
        float borderWidthDp = 1.5f;
        String fontScaleStr = "normal";
        int primaryTextColor = Color.parseColor("#FFFFFF");
        int accentTextColor = Color.parseColor("#FDE68A");
        int secondaryTextColor = Color.parseColor("#D6EEE5");
        String dateFormat = "full";
        boolean showDivider = true;

        if (styleObj != null) {
            bgColor = FalakWidgetProvider.parseHexColorSafe(styleObj.optString("bgColor", "#0A261E"), bgColor);
            opacityPct = styleObj.optInt("opacity", 78);
            radiusDp = styleObj.optInt("radius", 20);
            borderOn = styleObj.optBoolean("borderOn", true);
            borderColor = FalakWidgetProvider.parseHexColorSafe(styleObj.optString("borderColor", "#EAC676"), borderColor);
            try {
                borderWidthDp = Float.parseFloat(styleObj.optString("borderWidth", "1.5"));
            } catch (Exception ignored) {
                borderWidthDp = 1.5f;
            }
            fontScaleStr = styleObj.optString("fontScale", "normal");
            primaryTextColor = FalakWidgetProvider.parseHexColorSafe(styleObj.optString("primaryText", "#FFFFFF"), primaryTextColor);
            accentTextColor = FalakWidgetProvider.parseHexColorSafe(styleObj.optString("accentText", "#FDE68A"), accentTextColor);
            secondaryTextColor = FalakWidgetProvider.parseHexColorSafe(styleObj.optString("secondaryText", "#D6EEE5"), secondaryTextColor);
            dateFormat = styleObj.optString("dateFormat", "full");
            showDivider = styleObj.optBoolean("showDivider", true);
        }

        float scale = "small".equals(fontScaleStr) ? 0.86f : ("large".equals(fontScaleStr) ? 1.14f : 1.0f);
        String unitLabel = isWis ? "WIS" : zonaStr;

        Calendar mkNow = FalakMiniCalc.getCalendarForTz(tz);
        int tY = mkNow.get(Calendar.YEAR);
        int tM = mkNow.get(Calendar.MONTH) + 1;
        int tD = mkNow.get(Calendar.DAY_OF_MONTH);
        String todayIso = String.format(Locale.US, "%04d-%02d-%02d", tY, tM, tD);

        String hijriStr = null;
        String masehiStr = null;
        JSONObject syncedToday = FalakWidgetProvider.findDayInArray(daysArr, todayIso);
        if (syncedToday == null && rootJson != null && todayIso.equals(rootJson.optString("dateIso", ""))) {
            syncedToday = rootJson;
        }
        if (syncedToday != null) {
            hijriStr = syncedToday.optString("hijriStr", null);
            masehiStr = syncedToday.optString("masehiStr", null);
            korTotalHours = syncedToday.optDouble("korTotalHours", korTotalHours);
        }
        if (hijriStr == null || hijriStr.isEmpty() || masehiStr == null || masehiStr.isEmpty()) {
            FalakMiniCalc.DayData calc = FalakMiniCalc.computeForDate(
                    tY, tM, tD, latDeg, lonDeg, tz, hijriCorr,
                    hSubuh, hMaghrib, hIsya,
                    ihtSub, ihtDzu, ihtAsh, ihtMag, ihtIsy);
            if (hijriStr == null || hijriStr.isEmpty()) hijriStr = calc.hijriStr;
            if (masehiStr == null || masehiStr.isEmpty()) masehiStr = calc.masehiStr;
            korTotalHours = calc.korTotalHours;
        }
        if (hijriStr == null) hijriStr = "";
        if (masehiStr == null) masehiStr = "";

        String tzIdToUse;
        String fmt12;
        String fmt24;
        if (isWis) {
            int wisOffsetMin = (int) Math.round((tz - korTotalHours) * 60.0);
            String sign = wisOffsetMin >= 0 ? "+" : "-";
            int absMin = Math.abs(wisOffsetMin);
            int offH = Math.min(23, absMin / 60);
            int offM = absMin % 60;
            tzIdToUse = String.format(Locale.US, "GMT%s%02d:%02d", sign, offH, offM);
            fmt12 = "hh:mm";
            fmt24 = "hh:mm";
        } else {
            tzIdToUse = (tz == 7) ? "Asia/Jakarta"
                    : (tz == 8 ? "Asia/Makassar"
                    : (tz == 9 ? "Asia/Jayapura" : String.format(Locale.US, "GMT%+03d:00", tz)));
            fmt12 = "HH:mm";
            fmt24 = "HH:mm";
        }

        Bundle opts = mgr.getAppWidgetOptions(appWidgetId);
        int maxH = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, isCompact ? 76 : 120) : (isCompact ? 76 : 120);
        int minH = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, isCompact ? 76 : 120) : (isCompact ? 76 : 120);
        int minW = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250) : 250;
        int effH = maxH > 0 ? maxH : minH;

        boolean showMasehi = !"hijri".equals(dateFormat) && !"hide".equals(dateFormat);
        boolean showHijri = !"masehi".equals(dateFormat) && !"hide".equals(dateFormat);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.putExtra(FalakWidgetProvider.EXTRA_OPEN_TAB, "kalender");
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
                context, isCompact ? 2032 : 2031, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (!isCompact) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_clock_center);
            try {
                Bitmap bgBmp = FalakWidgetProvider.buildWidgetBgBitmap(
                        context, Math.max(240, minW), Math.max(96, effH),
                        bgColor, opacityPct, radiusDp, borderOn, borderColor, borderWidthDp);
                if (bgBmp != null) views.setImageViewBitmap(R.id.ivClockCenterBg, bgBmp);
            } catch (Throwable ignored) {}

            try {
                Bitmap pillBmp = buildPillBitmap(context, accentTextColor);
                if (pillBmp != null) views.setImageViewBitmap(R.id.ivClockCenterZoneBg, pillBmp);
            } catch (Throwable ignored) {}

            views.setString(R.id.tcClockCenter, "setTimeZone", tzIdToUse);
            views.setCharSequence(R.id.tcClockCenter, "setFormat12Hour", fmt12);
            views.setCharSequence(R.id.tcClockCenter, "setFormat24Hour", fmt24);
            views.setTextColor(R.id.tcClockCenter, primaryTextColor);
            views.setTextViewTextSize(R.id.tcClockCenter, TypedValue.COMPLEX_UNIT_SP, 48f * scale);

            views.setTextViewText(R.id.tvClockCenterZone, unitLabel);
            views.setTextColor(R.id.tvClockCenterZone, contrastTextColor(accentTextColor));
            views.setTextViewTextSize(R.id.tvClockCenterZone, TypedValue.COMPLEX_UNIT_SP, 11f * scale);

            boolean anyDate = showMasehi || showHijri;
            views.setViewVisibility(R.id.vClockCenterDiv, (showDivider && anyDate) ? View.VISIBLE : View.GONE);
            views.setInt(R.id.vClockCenterDiv, "setBackgroundColor", FalakWidgetProvider.applyAlpha(borderColor, 110));

            views.setViewVisibility(R.id.tvClockCenterMasehi, showMasehi ? View.VISIBLE : View.GONE);
            views.setTextViewText(R.id.tvClockCenterMasehi, masehiStr);
            views.setTextColor(R.id.tvClockCenterMasehi, secondaryTextColor);
            views.setTextViewTextSize(R.id.tvClockCenterMasehi, TypedValue.COMPLEX_UNIT_SP, 13f * scale);

            views.setViewVisibility(R.id.tvClockCenterHijri, showHijri ? View.VISIBLE : View.GONE);
            views.setTextViewText(R.id.tvClockCenterHijri, hijriStr);
            views.setTextColor(R.id.tvClockCenterHijri, accentTextColor);
            views.setTextViewTextSize(R.id.tvClockCenterHijri, TypedValue.COMPLEX_UNIT_SP, 12f * scale);

            views.setOnClickPendingIntent(R.id.clockCenterRoot, openPi);
            mgr.updateAppWidget(appWidgetId, views);
        } else {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_clock_compact);
            try {
                Bitmap bgBmp = FalakWidgetProvider.buildWidgetBgBitmap(
                        context, Math.max(250, minW), Math.max(68, effH),
                        bgColor, opacityPct, radiusDp, borderOn, borderColor, borderWidthDp);
                if (bgBmp != null) views.setImageViewBitmap(R.id.ivClockCompactBg, bgBmp);
            } catch (Throwable ignored) {}

            views.setString(R.id.tcClockCompact, "setTimeZone", tzIdToUse);
            views.setCharSequence(R.id.tcClockCompact, "setFormat12Hour", fmt12);
            views.setCharSequence(R.id.tcClockCompact, "setFormat24Hour", fmt24);
            views.setTextColor(R.id.tcClockCompact, primaryTextColor);
            views.setTextViewTextSize(R.id.tcClockCompact, TypedValue.COMPLEX_UNIT_SP, 40f * scale);

            String zoneSub = isWis ? "WIS • Waktu Istiwa'" : (unitLabel + " • Waktu Lokal");
            views.setTextViewText(R.id.tvClockCompactZone, zoneSub);
            views.setTextColor(R.id.tvClockCompactZone, accentTextColor);
            views.setTextViewTextSize(R.id.tvClockCompactZone, TypedValue.COMPLEX_UNIT_SP, 10.5f * scale);

            String dayPart = masehiStr;
            String datePart = "";
            int commaIdx = masehiStr.indexOf(',');
            if (commaIdx > 0) {
                dayPart = masehiStr.substring(0, commaIdx).trim();
                datePart = masehiStr.substring(commaIdx + 1).trim();
            }

            boolean anyDate = showMasehi || showHijri;
            views.setViewVisibility(R.id.vClockCompactDiv, (showDivider && anyDate) ? View.VISIBLE : View.GONE);
            views.setInt(R.id.vClockCompactDiv, "setBackgroundColor", FalakWidgetProvider.applyAlpha(borderColor, 130));

            views.setViewVisibility(R.id.tvClockCompactDay, showMasehi ? View.VISIBLE : View.GONE);
            views.setTextViewText(R.id.tvClockCompactDay, dayPart);
            views.setTextColor(R.id.tvClockCompactDay, primaryTextColor);
            views.setTextViewTextSize(R.id.tvClockCompactDay, TypedValue.COMPLEX_UNIT_SP, 15f * scale);

            views.setViewVisibility(R.id.tvClockCompactMasehi, (showMasehi && !datePart.isEmpty()) ? View.VISIBLE : View.GONE);
            views.setTextViewText(R.id.tvClockCompactMasehi, datePart);
            views.setTextColor(R.id.tvClockCompactMasehi, secondaryTextColor);
            views.setTextViewTextSize(R.id.tvClockCompactMasehi, TypedValue.COMPLEX_UNIT_SP, 12f * scale);

            views.setViewVisibility(R.id.tvClockCompactHijri, showHijri ? View.VISIBLE : View.GONE);
            views.setTextViewText(R.id.tvClockCompactHijri, hijriStr);
            views.setTextColor(R.id.tvClockCompactHijri, accentTextColor);
            views.setTextViewTextSize(R.id.tvClockCompactHijri, TypedValue.COMPLEX_UNIT_SP, 11.5f * scale);

            views.setOnClickPendingIntent(R.id.clockCompactRoot, openPi);
            mgr.updateAppWidget(appWidgetId, views);
        }
    }
}
