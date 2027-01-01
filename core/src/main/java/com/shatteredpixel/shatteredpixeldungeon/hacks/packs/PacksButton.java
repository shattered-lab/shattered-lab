/*
 * Shattered Lab
 * Content packs: the glowing chest button at hero select, centered above the hero name
 * (in landscape: next to the exit button, or left of the seats of a co-op party). It opens the content packs
 * window, pulses all the time and sparkles while no pack is on, so players notice the mods are there.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ui.Component;
import com.watabou.noosa.Game;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.particles.Emitter;

public class PacksButton extends IconButton {

	private static final int W = 20, H = 21;

	private final RectF insets;
	private final Component start, title, options;
	private Component seats;
	private Emitter sparks;
	private float time;
	private float alpha = 1;
	private float recount;
	private int on = -1;

	public PacksButton(Component start, Component title, Component options){
		super(new ItemSprite(ItemSpriteSheet.CHEST));
		this.start = start;
		this.title = title;
		this.options = options;
		insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f / PixelScene.defaultZoom);
		setSize(W, H);
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		sparks = new Emitter();
		add(sparks);
	}

	@Override
	protected void layout() {
		super.layout();
		if (sparks != null) sparks.pos(x + 3, y + 3, width - 6, height - 6);
	}

	@Override
	protected void onClick() {
		super.onClick();
		ShatteredPixelDungeon.scene().addToFront(WndPacksSimple.open());
	}

	@Override
	protected String hoverText() {
		return Messages.get(WndPacksIntro.class, "button", Packs.enabledCount(), Packs.all().size());
	}

	public void seats(Component seats){
		this.seats = seats;
	}

	//hero select fades its buttons out when idle; this one follows
	public void fade(float alpha){
		this.alpha = alpha;
		enable(alpha != 0);
	}

	@Override
	public void update() {
		super.update();

		boolean show = !Net.isClient() && !SPDSettings.intro() && !Packs.all().isEmpty();
		float nx, ny;
		if (!PixelScene.landscape()){
			Component anchor = start.visible ? start : title;
			nx = (anchor.left() + anchor.right() - W) / 2f;
			ny = anchor.top() - H - 2;
			if (options.visible && nx < options.right() && nx + W > options.left()
					&& ny < options.bottom() && ny + H > options.top()) show = false;
		} else {
			nx = Camera.main.width - insets.right - 44 - W;
			//the seats of a co-op party are there: left of them
			if (seats != null) nx = seats.left() - 4 - W;
			ny = insets.top + 4;
		}
		visible = show;
		active = show && alpha != 0;
		if (nx != x || ny != y) setPos(nx, ny);

		time += Game.elapsed;
		//the pack switches live in the settings: count them a few times a second, not every frame
		if ((recount -= Game.elapsed) <= 0 || on < 0){
			on = Packs.enabledCount();
			recount = 0.25f;
		}
		if (icon != null){
			float p = (float) (Math.sin(time * 4) + 1) / 2f;
			icon.hardlight(1f + 0.7f * p, 1f + 0.55f * p, 1f + 0.1f * p);
			icon.alpha(alpha);
		}

		boolean sparkle = show && alpha != 0 && on == 0;
		if (sparkle && !sparks.on) sparks.pour(Speck.factory(Speck.LIGHT), 0.35f);
		else if (!sparkle && sparks.on) sparks.on = false;
	}
}
