/*
 * Shattered Lab
 * Mod changelog - shown first on the "Changes" screen.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeInfo;

import java.util.ArrayList;

public class ShdChanges {

	private static String m(String key){
		return Messages.get(ShdChanges.class, key);
	}

	public static void addAllChanges(ArrayList<ChangeInfo> changeInfos){
		ChangeInfo v32 = new ChangeInfo(m("title32"), true, m("intro32"));
		v32.hardlight(0x66FF66);
		changeInfos.add(v32);
		v32.addButton(new ChangeButton(Icons.get(Icons.TALENT), m("heroes32"), m("heroes32_desc")));
		v32.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court.RatKingCourtPack().icon(), m("bosses32"), m("bosses32_desc")));
		v32.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots.AntiworldRobots().icon(), m("robots32"), m("robots32_desc")));
		v32.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.MagicLingChristmas().icon(), m("places32"), m("places32_desc")));
		v32.addButton(new ChangeButton(new ItemSprite(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.CramSheet.CURSED_BALL), m("updates32"), m("updates32_desc")));

		ChangeInfo v31 = new ChangeInfo(m("title31"), true, m("intro31"));
		v31.hardlight(0x66FF66);
		changeInfos.add(v31);
		v31.addButton(new ChangeButton(new ItemSprite(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.CramSheet.CURSED_BALL), m("packs31"), m("packs31_desc")));
		v31.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.TORCH), m("light31"), m("light31_desc")));
		v31.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK), m("origin31"), m("origin31_desc")));

		ChangeInfo v30 = new ChangeInfo(m("title30"), true, m("intro30"));
		v30.hardlight(0x66FF66);
		changeInfos.add(v30);
		v30.addButton(new ChangeButton(Icons.get(Icons.TALENT), m("coop30"), m("coop30_desc")));
		v30.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RAT_SKULL), m("bots30"), m("bots30_desc")));
		v30.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CHEST), m("packs30"), m("packs30_desc")));
		v30.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_HOURGLASS), m("timer30"), m("timer30_desc")));
		v30.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.AMULET), m("fixes30"), m("fixes30_desc")));

		ChangeInfo v21 = new ChangeInfo(m("title21"), true, m("intro21"));
		v21.hardlight(0x66FF66);
		changeInfos.add(v21);
		v21.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SUNDIAL), m("rituals21"), m("rituals21_desc")));
		v21.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_GRIMOIRE), m("tarot21"), m("tarot21_desc")));
		v21.addButton(new ChangeButton(Icons.get(Icons.TALENT), m("blade21"), m("blade21_desc")));
		v21.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.AMULET), m("fixes21"), m("fixes21_desc")));

		ChangeInfo v20 = new ChangeInfo(m("title20"), true, m("intro20"));
		v20.hardlight(0x66FF66);
		changeInfos.add(v20);
		v20.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CHEST), m("packs20"), m("packs20_desc")));
		v20.addButton(new ChangeButton(Icons.get(Icons.TALENT), m("heroes20"), m("heroes20_desc")));
		v20.addButton(new ChangeButton(Icons.get(Icons.STAIRS), m("places20"), m("places20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sandbox.items.SandboxSheet.RING_TIME), m("items20"), m("items20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RAT_SKULL), m("mobs20"), m("mobs20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.PetSheet.EGG), m("pets20"), m("pets20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_GRIMOIRE), m("rules20"), m("rules20_desc")));
		v20.addButton(new ChangeButton(Icons.get(Icons.ENTER), m("normal20"), m("normal20_desc")));
		v20.addButton(new ChangeButton(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui.TcIcons.get(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui.TcIcons.CHALLENGE_GOLD_OOZE), m("toocruel20"), m("toocruel20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK), m("library20"), m("library20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_SCROLL_DEGRADE), m("degrade20"), m("degrade20_desc")));
		v20.addButton(new ChangeButton(FeedbackIcons.bubble(), m("contact20"), m("contact20_desc")));
		v20.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.AMULET), m("fixes20"), m("fixes20_desc")));

		ChangeInfo v121 = new ChangeInfo(m("title121"), true, m("intro121"));
		v121.hardlight(0x66FF66);
		changeInfos.add(v121);
		v121.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), m("gfx121"), m("gfx121_desc")));
		v121.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_CHAINS), m("fixes121"), m("fixes121_desc")));

		ChangeInfo v12 = new ChangeInfo(m("title12"), true, m("intro12"));
		v12.hardlight(0x66FF66);
		changeInfos.add(v12);
		v12.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.TORCH), m("fx12"), m("fx12_desc")));
		v12.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.POTION_CRIMSON), m("fixes12"), m("fixes12_desc")));

		ChangeInfo v112 = new ChangeInfo(m("title112"), true, m("intro112"));
		v112.hardlight(0x66FF66);
		changeInfos.add(v112);
		v112.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_SCROLL_MEGA), m("mega112"), m("mega112_desc")));
		v112.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_WAND_ALL), m("fixes112"), m("fixes112_desc")));

		ChangeInfo v111 = new ChangeInfo(m("title111"), true, m("intro111"));
		v111.hardlight(0x66FF66);
		changeInfos.add(v111);
		v111.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_BESTIARY), m("fixes111"), m("fixes111_desc")));

		ChangeInfo v11 = new ChangeInfo(m("title11"), true, m("intro11"));
		v11.hardlight(0x66FF66);
		changeInfos.add(v11);
		v11.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DEWDROP), m("fixes11"), m("fixes11_desc")));
		v11.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_GRIMOIRE), m("str11"), m("str11_desc")));
		v11.addButton(new ChangeButton(Icons.get(Icons.LANGS), m("uk11"), m("uk11_desc")));
		v11.addButton(new ChangeButton(Icons.get(Icons.DATA), m("reports11"), m("reports11_desc")));

		ChangeInfo info = new ChangeInfo(m("title"), true, m("intro"));
		info.hardlight(0x66FF66);
		changeInfos.add(info);

		info.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK), m("library"), m("library_desc")));
		info.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_GRIMOIRE), m("grimoire"), m("grimoire_desc")));
		info.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_HOURGLASS), m("tools"), m("tools_desc")));
		info.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_BESTIARY), m("arena"), m("arena_desc")));
		info.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_SCROLL_DEGRADE), m("items"), m("items_desc")));
		info.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HACK_BAG_OF_HOLDING), m("qol"), m("qol_desc")));
	}
}
