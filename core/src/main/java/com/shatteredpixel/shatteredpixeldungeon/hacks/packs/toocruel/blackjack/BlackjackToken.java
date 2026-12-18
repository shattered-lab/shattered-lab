// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BlackjackToken (tcpd/items/BlackjackToken.kt, Currency.kt): lies where an item was (Blackjack).
// Picked up like gold, it adds to the run's tokens (TcState.tokens), which buy items from the Blackjack keeper.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BlackjackToken extends Item {

	//the fork's colour of the token currency
	public static final int COLOR = 0x3D993D;

	{
		image = TcSheet.BLACKJACK_TOKEN;
		stackable = true;
	}

	public BlackjackToken(){
		this(1);
	}

	public BlackjackToken(int value){
		quantity = value;
	}

	//tokens for an item: 0 for a worthless item, else a third to all of its gold value (at least 1)
	public static int amountForItem(Item item){
		if (item.value() == 0) return 0;
		return Math.max(1, (int) (item.value() * Random.NormalFloat(0.33f, 1f)));
	}

	//the fork's CurrencyItem.isCurrency
	public static boolean isCurrency(Item item){
		return item instanceof BlackjackToken || item instanceof Gold || item instanceof EnergyCrystal;
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		return new ArrayList<>();
	}

	@Override
	public boolean doPickUp(Hero hero, int pos){
		Catalog.setSeen(getClass());
		Statistics.itemTypesDiscovered.add(getClass());
		TcState.tokens += quantity;
		GameScene.pickUp(this, pos);
		hero.sprite.showStatus(COLOR, Integer.toString(quantity));
		hero.spendAndNext(pickupDelay());
		Sample.INSTANCE.play(Assets.Sounds.GOLD, 1, 1, Random.Float(0.4f, 0.6f));
		updateQuickslot();
		return true;
	}

	@Override
	public int value(){
		return quantity;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}
}
