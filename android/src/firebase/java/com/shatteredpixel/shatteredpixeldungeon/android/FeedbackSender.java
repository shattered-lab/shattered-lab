package com.shatteredpixel.shatteredpixeldungeon.android;

import android.content.Context;
import com.shatteredpixel.shatteredpixeldungeon.hacks.Feedback;
import com.watabou.noosa.Game;

final class FeedbackSender {
	static void install() {
		Feedback.sender = (category, text, rating, callback) -> {
			Context ctx = AndroidLauncher.instance.getApplicationContext();
			new Thread(() -> {
				String result = FeedbackClient.send(ctx, category, text, rating, Game.versionCode);
				Game.runOnRenderThread(() -> callback.done(result));
			}, "Feedback").start();
		};
	}
}
