package com.kalender.falak;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class FalakClockCenterWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        if (context == null || appWidgetManager == null || appWidgetIds == null) return;
        final Context appCtx = context.getApplicationContext();
        final int[] idsCopy = appWidgetIds.clone();
        final PendingResult pr = goAsync();
        FalakWidgetProvider.runInBackground(() -> {
            try {
                AppWidgetManager mgr = AppWidgetManager.getInstance(appCtx);
                for (int id : idsCopy) {
                    FalakClockWidgetHelper.updateClockWidget(appCtx, mgr, id, false);
                }
                FalakWidgetProvider.ensureBackgroundSchedules(appCtx);
            } catch (Throwable ignored) {
            } finally {
                try { pr.finish(); } catch (Throwable ignored) {}
            }
        });
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        FalakWidgetProvider.runInBackground(() -> {
            updateAllWidgets(appCtx);
            FalakWidgetProvider.ensureBackgroundSchedules(appCtx);
        });
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        FalakWidgetProvider.cleanupSchedulesIfNoWidgets(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager, int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        FalakWidgetProvider.runInBackground(() -> {
            try {
                FalakClockWidgetHelper.updateClockWidget(appCtx, AppWidgetManager.getInstance(appCtx), appWidgetId, false);
            } catch (Throwable ignored) {
            }
        });
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            super.onReceive(context, intent);
            String action = intent != null ? intent.getAction() : null;
            if (context != null && (FalakWidgetProvider.ACTION_REFRESH.equals(action)
                    || Intent.ACTION_BOOT_COMPLETED.equals(action)
                    || "android.intent.action.QUICKBOOT_POWERON".equals(action)
                    || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                    || Intent.ACTION_USER_PRESENT.equals(action)
                    || Intent.ACTION_TIME_CHANGED.equals(action)
                    || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                    || Intent.ACTION_DATE_CHANGED.equals(action))) {
                final Context appCtx = context.getApplicationContext();
                final PendingResult pr = goAsync();
                FalakWidgetProvider.runInBackground(() -> {
                    try {
                        updateAllWidgets(appCtx);
                        FalakWidgetProvider.ensureBackgroundSchedules(appCtx);
                    } catch (Throwable ignored) {
                    } finally {
                        try { pr.finish(); } catch (Throwable ignored) {}
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    public static void updateAllWidgets(Context context) {
        try {
            if (context == null) return;
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            if (mgr == null) return;
            ComponentName cn = new ComponentName(context, FalakClockCenterWidgetProvider.class);
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids != null && ids.length > 0) {
                for (int id : ids) {
                    FalakClockWidgetHelper.updateClockWidget(context, mgr, id, false);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
