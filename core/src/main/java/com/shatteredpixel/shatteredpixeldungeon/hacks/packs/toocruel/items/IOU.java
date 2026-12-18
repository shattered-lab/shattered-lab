// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's IOU (tcpd/items/IOU.kt): lies where a protected item was. Picking it up only tells which item the
// boss of the area will pay out (Protected Goods).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class IOU extends Item {

	{
		image = ItemSpriteSheet.GUIDE_PAGE;
	}

	private String messageKey = "iou";
	//what it stands for (the fork's DummyItem when unknown)
	private Item item = new Gold();

	public IOU(){
	}

	public IOU(String messageKey, Item item){
		this.messageKey = messageKey;
		this.item = item;
	}

	public static IOU protectedItem(Item item){
		return new IOU("protected", item);
	}

	public Item item(){
		return item;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public String name(){
		return Messages.get(this, messageKey + "_name", item.name());
	}

	@Override
	public String desc(){
		return Messages.get(this, messageKey + "_desc", Messages.titleCase(item.name()));
	}

	@Override
	public boolean doPickUp(Hero hero, int pos){
		GLog.w(desc());
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		hero.spendAndNext(TIME_TO_PICK_UP);
		return true;
	}

	private static final String MESSAGE_KEY = "message_key";
	private static final String ITEM = "item";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(MESSAGE_KEY, messageKey);
		bundle.put(ITEM, item);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		messageKey = bundle.getString(MESSAGE_KEY);
		Item i = (Item) bundle.get(ITEM);
		if (i != null) item = i;
	}
}
