/*
 * Shattered Lab
 * Crash reports via Firebase Crashlytics. Compiled only in the Firebase build
 * (build_apk.sh, FIREBASE=1); the launcher loads the class via reflection.
 * Collection is off by default in the manifest (firebase_crashlytics_collection_enabled=false)
 * and is turned on only after the player agrees.
 * Play statistics via Firebase Analytics, without the advertising ID and also off until the player agrees.
 */

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.watabou.utils.CrashReports;

public class FirebaseReports extends CrashReports {

	private final FirebaseCrashlytics crashlytics;
	private FirebaseAnalytics analytics;
	private String installer = "unknown";

	public FirebaseReports(){
		//throws IllegalStateException if FirebaseApp did not start (no google_app_id etc.)
		crashlytics = FirebaseCrashlytics.getInstance();
		FeedbackSender.install();
		try {
			Context context = FirebaseApp.getInstance().getApplicationContext();
			analytics = FirebaseAnalytics.getInstance(context);
			String from = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
					? context.getPackageManager().getInstallSourceInfo(context.getPackageName()).getInstallingPackageName()
					: context.getPackageManager().getInstallerPackageName(context.getPackageName());
			if (from != null) installer = from.length() > 36 ? from.substring(from.length() - 36) : from;
		} catch (Throwable t) {
			crashlytics.log("no statistics: " + t);
		}
	}

	@Override
	public boolean hasStats() {
		return analytics != null;
	}

	@Override
	protected void setStats(boolean enabled) {
		if (analytics == null) return;
		analytics.setAnalyticsCollectionEnabled(enabled);
		if (enabled) analytics.setUserProperty("installed_by", installer);
		else analytics.resetAnalyticsData();
	}

	@Override
	protected void stat(String name, Object... values) {
		if (analytics == null) return;
		Bundle b = new Bundle();
		for (int i = 0; i + 1 < values.length; i += 2) {
			if (values[i + 1] instanceof Number) {
				b.putLong((String) values[i], ((Number) values[i + 1]).longValue());
			} else {
				String text = String.valueOf(values[i + 1]);
				b.putString((String) values[i], text.length() > 100 ? text.substring(0, 100) : text);
			}
		}
		analytics.logEvent(name, b);
	}

	@Override
	public void setEnabled(boolean enabled) {
		crashlytics.setCrashlyticsCollectionEnabled(enabled);
		if (enabled) {
			crashlytics.sendUnsentReports();
		} else {
			crashlytics.deleteUnsentReports();
		}
	}

	@Override
	public void nonFatal(Throwable t) {
		crashlytics.recordException(t);
	}

	@Override
	public void key(String key, String value) {
		crashlytics.setCustomKey(key, value);
	}

	@Override
	public void log(String message) {
		crashlytics.log(message);
	}
}
