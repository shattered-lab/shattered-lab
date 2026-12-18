package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import static com.shatteredpixel.shatteredpixeldungeon.hacks.Feedback.label;

public final class WndFeedback extends Window {
	private final StyledButton[] categories = new StyledButton[4];
	private final IconButton[] stars = new IconButton[5];
	private final StyledButton edit, send, cancel;
	private int selected, rating;
	private String draft = "";
	private boolean busy;

	public WndFeedback() {
		boolean wide = PixelScene.landscape();
		int w = wide ? 222 : 120;
		int columns = wide ? 4 : 2;
		int cell = (w+2)/columns;
		int base = wide ? 38 : 57;
		RenderedTextBlock title = PixelScene.renderTextBlock(label("title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos(Math.round((w-title.width()+18)/2), 4);
		add(title);
		Image bubble = FeedbackIcons.bubble();
		bubble.x = title.left()-18;
		bubble.y = 1;
		add(bubble);

		int half = w/2-1;
		for (int i=0; i<categories.length; i++) {
			final int index = i;
			categories[i] = new StyledButton(Chrome.Type.GREY_BUTTON, label(Feedback.category(i)), 7) {
				@Override protected void onClick() {
					select(index);
				}
			};
			categories[i].setRect((i%columns)*cell, 17+(i/columns)*19, cell-2, 17);
			add(categories[i]);
		}
		select(0);

		RenderedTextBlock caption = PixelScene.renderTextBlock(label("stars"), 6);
		caption.setPos(Math.round((w-caption.width())/2), base);
		add(caption);
		for (int i=0; i<stars.length; i++) {
			final int value = i+1;
			stars[i] = new IconButton(FeedbackIcons.star(false)) {
				@Override protected void onClick() {
					rating = rating == value ? 0 : value;
					for (int j=0; j<stars.length; j++) stars[j].icon(FeedbackIcons.star(j < rating));
				}
			};
			stars[i].setRect(w/2-55+i*22, base+7, 22, 19);
			add(stars[i]);
		}

		edit = new StyledButton(Chrome.Type.GREY_BUTTON, label("edit"), 8) {
			@Override protected void onClick() {
				WndFeedback.this.parent.addToFront(new WndTextInput(label("hint"), null, draft,
						Feedback.LIMIT, true, label("done"), label("cancel")) {
					@Override public void onSelect(boolean positive, String text) {
						if (positive) setDraft(text);
					}
				});
			}
		};
		edit.setRect(0, base+28, w, 18);
		add(edit);
		RenderedTextBlock notice = PixelScene.renderTextBlock(label("notice"), 6);
		notice.maxWidth(w-2);
		notice.hardlight(0xCCCCCC);
		notice.setPos(1, base+50);
		add(notice);

		int y = (int)Math.ceil(notice.bottom()) + 4;
		cancel = new StyledButton(Chrome.Type.GREY_BUTTON, label("cancel"), 8) {
			@Override protected void onClick() {
				hide();
			}
		};
		cancel.setRect(0, y, half-6, 18);
		add(cancel);
		send = new RedButton(label("send"), 8) {
			@Override protected void onClick() {
				submit();
			}
		};
		send.setRect(half-4, y, half+6, 18);
		add(send);
		send.enable(false);
		resize(w, y+18);
	}

	private void select(int index) {
		selected = index;
		for (int i=0; i<categories.length; i++)
			categories[i].textColor(i == selected ? TITLE_COLOR : WHITE);
	}

	private void setDraft(String text) {
		draft = text;
		edit.text(label("edit") + (text.isEmpty() ? "" : "  " + text.length() + "/" + Feedback.LIMIT));
		send.enable(Feedback.valid(text, rating));
	}

	private void submit() {
		if (busy || !Feedback.valid(draft, rating)) return;
		setBusy(true);
		Feedback.sender.send(Feedback.category(selected), draft.trim(), rating, status -> {
			Group scene = parent;
			if (scene == null) return;
			if ("success".equals(status)) hide();
			else setBusy(false);
			scene.addToFront(new WndMessage(label(status)));
		});
	}

	private void setBusy(boolean value) {
		busy = value;
		for (StyledButton option : categories) option.enable(!busy);
		for (IconButton star : stars) star.enable(!busy);
		edit.enable(!busy);
		cancel.enable(!busy);
		send.enable(!busy);
		send.text(label(busy ? "sending" : "send"));
	}

	@Override public void onBackPressed() {
		if (!busy) super.onBackPressed();
	}
}
