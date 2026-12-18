package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Group;

public final class Feedback {
	public interface Result { void done(String status); }
	public interface Sender { void send(String category, String text, int rating, Result callback); }
	public static Sender sender;
	public static final int LIMIT = 1500;

	public static String label(String key) {
		return Messages.get(Feedback.class, key);
	}

	public static String category(int index) {
		return new String[]{"feedback", "bug", "idea", "balance"}[index];
	}

	public static boolean valid(String text, int stars) {
		return text != null && !text.trim().isEmpty() && text.length() <= LIMIT && stars >= 0 && stars <= 5;
	}

	public static StyledButton button(Group parent, Chrome.Type style) {
		if (sender == null) return null;
		StyledButton button = new StyledButton(style, label("button")) {
			@Override protected void onClick() {
				parent.addToFront(new WndFeedback());
			}
		};
		button.icon(FeedbackIcons.bubble());
		parent.add(button);
		return button;
	}

	public static void layout(StyledButton button, StyledButton play, StyledButton support,
			StyledButton rankings, StyledButton journal, StyledButton news, boolean wide) {
		if (button == null) return;
		float height = play.height();
		if (support.reqWidth() > rankings.width() - 4) support.icon(Icons.COIN_SML.get());
		if (wide) {
			if (play.reqWidth() > rankings.width() - 4) play.text(label("play"));
			play.setRect(rankings.left(), play.top(), rankings.width(), height);
			support.setRect(journal.left(), play.top(), journal.width(), height);
			button.setRect(news.left(), play.top(), news.width(), height);
		} else {
			float extra = Math.min(Math.max(0, support.reqWidth()+4-rankings.width()),
					Math.max(0, journal.width()-button.reqWidth()-4));
			support.setRect(rankings.left(), support.top(), rankings.width()+extra, height);
			button.setRect(journal.left()+extra, support.top(), journal.width()-extra, height);
		}
	}

	public static void fade(StyledButton button, float alpha) {
		if (button == null) return;
		button.enable(alpha != 0);
		button.alpha(alpha);
	}
}
