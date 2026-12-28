/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Rat King's third armor ability, Omni-Ability: holds one armor ability rolled at random from the
 * non-Cleric vanilla classes' abilities plus Ratmogrify and Wrath (with Wrath half as likely and Ratmogrify
 * three-quarters as likely, as in rkpd2), transfers the hero's tier-4 talent points into it, rolls a new
 * ability after each use, and keeps live summons and active trackers usable and talent-backed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpectralBlades;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseAbility;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHeroInfo;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class OmniAbility extends ArmorAbility {

	private ArmorAbility armorAbility = null;

	@Override
	public void use(ClassArmor armor, Hero hero) {
		if (armorAbility == null) {
			setArmorAbility(hero);
		} else {
			armorAbility.use(armor, hero);
		}
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		//delegated through use() to the held ability
	}

	public ArmorAbility activeAbility() {
		return armorAbility;
	}

	public void setArmorAbility() {
		setArmorAbility(Dungeon.hero());
	}

	public void setArmorAbility(Hero hero) {
		Set<ArmorAbility> pool = new LinkedHashSet<>(abilities());
		pool.removeAll(activeAbilities(hero));

		//Rat King's abilities show up less, as in rkpd2
		if (Random.Int(2) == 0) pool.remove(new Wrath());
		if (Random.Int(4) == 0) pool.remove(new Ratmogrify());

		pool.remove(armorAbility);

		ArmorAbility prev = armorAbility;
		armorAbility = Objects.requireNonNull(Random.element(pool));
		showTransmuting(hero, prev, armorAbility);
		Item.updateQuickslot();
		if (hero != null && hero.talents.size() >= 4) {
			hero.talents.set(3, transferTalents(hero, armorAbility));
		}
	}

	@Override
	public int targetedPos(Char user, int dst) {
		return armorAbility != null ? armorAbility.targetedPos(user, dst) : super.targetedPos(user, dst);
	}

	@Override
	public boolean useTargeting() {
		return armorAbility != null ? armorAbility.useTargeting() : super.useTargeting();
	}

	@Override
	public String targetingPrompt() {
		return armorAbility != null ? armorAbility.targetingPrompt() : super.targetingPrompt();
	}

	@Override
	public float chargeUse(Hero hero) {
		return armorAbility != null ? armorAbility.chargeUse(hero) : 0;
	}

	@Override
	public int icon() {
		return armorAbility != null ? armorAbility.icon() : super.icon();
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (armorAbility != null) {
			desc += "\n\n"
					+ Messages.get(this, "ability_desc")
					+ "\n" + armorAbility.desc();
		}
		return desc;
	}

	@Override
	public String shortDesc() {
		String desc = super.shortDesc();
		if (armorAbility != null) {
			desc += "\n\n"
					+ Messages.get(this, "ability_desc")
					+ "\n" + armorAbility.shortDesc();
		}
		return desc;
	}

	@Override
	public Talent[] talents() {
		return armorAbility != null ? armorAbility.talents() : new Talent[0];
	}

	@Override
	public String actionName() {
		return armorAbility != null ? armorAbility.actionName() : super.actionName();
	}

	private static final String ABILITY = "armorAbility";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ABILITY, armorAbility);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		armorAbility = (ArmorAbility) bundle.get(ABILITY);
	}

	//---------------- pool ----------------

	//Only the non-Cleric vanilla classes' abilities plus Ratmogrify and Wrath, as in rkpd2.
	//Pack classes (Samurai and others) are excluded.
	private static Set<ArmorAbility> cachedAbilities;

	public static synchronized Set<ArmorAbility> abilities() {
		if (cachedAbilities == null) {
			LinkedHashSet<ArmorAbility> set = new LinkedHashSet<>();
			for (HeroClass cls : new HeroClass[]{
					HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST}) {
				set.addAll(Arrays.asList(cls.armorAbilities()));
			}
			set.add(new Ratmogrify());
			set.add(new Wrath());
			cachedAbilities = Collections.unmodifiableSet(set);
		}
		return cachedAbilities;
	}

	//---------------- talent transfer and tracking ----------------

	public static boolean isApplicable() {
		return isApplicable(Dungeon.hero());
	}

	public static boolean isApplicable(Hero hero) {
		return hero != null && hero.armorAbility instanceof OmniAbility;
	}

	public static void markAbilityUsed(ArmorAbility ability) {
		markAbilityUsed(Dungeon.hero(), ability);
	}

	public static void markAbilityUsed(Hero hero, ArmorAbility ability) {
		if (isApplicable(hero) && ability != null) {
			OmniAbility omni = (OmniAbility) hero.armorAbility;
			if (ability.equals(omni.armorAbility)) {
				omni.setArmorAbility(hero);
			}
		}
	}

	public static LinkedHashMap<Talent, Integer> transferTalents(ArmorAbility armorAbility) {
		return transferTalents(Dungeon.hero(), armorAbility);
	}

	public static LinkedHashMap<Talent, Integer> transferTalents(Hero hero, ArmorAbility armorAbility) {
		LinkedHashMap<Talent, Integer> talents = new LinkedHashMap<>();
		if (hero == null || hero.talents.size() < 4 || armorAbility == null) return talents;
		Iterator<Integer> iterator = hero.talents.get(3).values().iterator();
		for (Talent talent : armorAbility.talents()) {
			talents.put(talent, iterator.hasNext() ? iterator.next() : 0);
		}
		return talents;
	}

	public static Integer findTalent(Talent talent) {
		return findTalent(Dungeon.hero(), talent);
	}

	public static Integer findTalent(Hero hero, Talent talent) {
		if (!isApplicable(hero)) return null;
		for (ArmorAbility ability : trackedAbilities(hero)) {
			for (Talent t : ability.talents()) {
				if (t == talent) return transferTalents(hero, ability).get(talent);
			}
		}
		return null;
	}

	public static Set<ArmorAbility> trackedAbilities() {
		return trackedAbilities(Dungeon.hero());
	}

	public static Set<ArmorAbility> trackedAbilities(Hero hero) {
		LinkedHashSet<ArmorAbility> r = new LinkedHashSet<>();
		if (isApplicable(hero)) {
			ArmorAbility held = ((OmniAbility) hero.armorAbility).armorAbility;
			for (ArmorAbility ability : abilities()) {
				if ((isAbilityActive(ability, hero) || isAbilityTracked(ability, hero))
						&& !ability.equals(held)) {
					r.add(ability);
				}
			}
		}
		return r;
	}

	public static Set<ArmorAbility> activeAbilities() {
		return activeAbilities(Dungeon.hero());
	}

	public static Set<ArmorAbility> activeAbilities(Hero hero) {
		Set<ArmorAbility> set = trackedAbilities(hero);
		for (Iterator<ArmorAbility> i = set.iterator(); i.hasNext(); ) {
			if (!isAbilityActive(i.next(), hero)) i.remove();
		}
		return set;
	}

	public static Map<String, ArmorAbility> additionalActions() {
		return additionalActions(Dungeon.hero());
	}

	public static Map<String, ArmorAbility> additionalActions(Hero hero) {
		LinkedHashMap<String, ArmorAbility> map = new LinkedHashMap<>();
		for (ArmorAbility ability : activeAbilities(hero)) {
			map.put(ability.actionName(), ability);
		}
		return map;
	}

	//Centralized isTracked/isActive checks matching rkpd2's per-ability overrides without editing vanilla abilities.
	public static boolean isAbilityTracked(ArmorAbility ability, Hero hero) {
		if (ability == null || hero == null) return false;
		if (ability.isTracked(hero)) return true;
		if (ability instanceof Endure) {
			return hero.buff(Endure.EndureTracker.class) != null;
		} else if (ability instanceof SmokeBomb) {
			return hasChar(SmokeBomb.NinjaLog.class);
		} else if (ability instanceof DeathMark) {
			return hasCharBuff(DeathMark.DeathMarkTracker.class);
		} else if (ability instanceof NaturesPower) {
			return hero.buff(NaturesPower.naturesPowerTracker.class) != null;
		} else if (ability instanceof Challenge) {
			return hasCharBuff(Challenge.DuelParticipant.class);
		} else if (ability instanceof Feint) {
			return hasChar(Feint.AfterImage.class);
		} else if (ability instanceof Ratmogrify) {
			return hasChar(Rat.class) || hasChar(Ratmogrify.TransmogRat.class);
		}
		return false;
	}

	public static boolean isAbilityActive(ArmorAbility ability, Hero hero) {
		if (ability == null || hero == null) return false;
		if (ability.isActive(hero)) return true;
		if (ability instanceof SpiritHawk) {
			return hasChar(SpiritHawk.HawkAlly.class);
		} else if (ability instanceof ShadowClone) {
			return hasChar(ShadowClone.ShadowAlly.class);
		} else if (ability instanceof WarpBeacon) {
			return hero.buff(WarpBeacon.WarpBeaconTracker.class) != null;
		} else if (ability instanceof DeathMark) {
			return hero.buff(DeathMark.DoubleMarkTracker.class) != null;
		} else if (ability instanceof Challenge) {
			return hero.buff(Challenge.EliminationMatchTracker.class) != null;
		}
		return false;
	}

	private static boolean hasChar(Class<? extends Char> cls) {
		for (Char ch : Actor.chars()) {
			if (cls.isInstance(ch)) return true;
		}
		return false;
	}

	private static boolean hasCharBuff(Class<? extends Buff> cls) {
		for (Char ch : Actor.chars()) {
			if (ch.buff(cls) != null) return true;
		}
		return false;
	}

	//---------------- vanilla hooks (ArmorAbility, ClassArmor, ItemSlot) ----------------

	private static boolean isAsync(ArmorAbility ability) {
		return ability instanceof HeroicLeap
				|| ability instanceof Shockwave
				|| ability instanceof ElementalBlast
				|| ability instanceof WildMagic
				|| ability instanceof SpectralBlades
				|| ability instanceof ElementalStrike;
	}

	private static boolean hasStaffWand(Hero hero) {
		MagesStaff staff = hero.belongings.getItem(MagesStaff.class);
		return staff != null && staff.wandClass() != null;
	}

	//ArmorAbility.use: detects when Omni's held ability completes and rolls the next one.
	//Non-Omni heroes pay a single instanceof check and draw no RNG.
	public static void runActivate(ArmorAbility ability, ClassArmor armor, Hero hero, Integer target, Runnable activate) {
		if (!isApplicable(hero)) {
			activate.run();
			return;
		}
		OmniAbility omni = (OmniAbility) hero.armorAbility;
		boolean isHeld = ability != null && ability.equals(omni.armorAbility);
		if (!isHeld) {
			activate.run();
			return;
		}

		float chargeBefore = armor.charge;
		boolean hadBeacon = hero.buff(WarpBeacon.WarpBeaconTracker.class) != null;

		activate.run();

		//re-check in case the ability already triggered markAbilityUsed (e.g. Wrath shadow step)
		if (!isApplicable(hero) || !ability.equals(((OmniAbility) hero.armorAbility).armorAbility)) {
			return;
		}

		if (armor.charge < chargeBefore - 1e-4f) {
			if (isAsync(ability)) {
				//Wait until the ability's animation callbacks finish and read its talents
				PendingRoll roll = Buff.affect(hero, PendingRoll.class);
				roll.usedAbility = ability.getClass();
			} else {
				markAbilityUsed(hero, ability);
			}
		} else if (ability instanceof WarpBeacon && !hadBeacon
				&& hero.buff(WarpBeacon.WarpBeaconTracker.class) != null) {
			//Setting a Warp Beacon costs no charge but still rolls Omni, as in rkpd2
			markAbilityUsed(hero, ability);
		} else if (ability instanceof ElementalBlast && target != null && !hasStaffWand(hero)) {
			//Prevent getting stuck on ElementalBlast without a staff, as in rkpd2
			markAbilityUsed(hero, ability);
		} else if (ability instanceof WildMagic && target != null && target != hero.pos) {
			//Prevent getting stuck on WildMagic with no charged wands, as in rkpd2
			markAbilityUsed(hero, ability);
		}
	}

	//ClassArmor.actions: exposes active summon/tracker actions alongside AC_ABILITY
	public static void addActions(Hero hero, ArrayList<String> actions) {
		if (!isApplicable(hero)) return;
		actions.addAll(additionalActions(hero).keySet());
	}

	//ClassArmor.actionName: displays additional action keys without NO_TEXT_FOUND
	public static String actionLabel(String action, Hero hero, String fallback) {
		if (isApplicable(hero) && additionalActions(hero).containsKey(action)) {
			return action;
		}
		return fallback;
	}

	//ClassArmor.execute(Hero): when active abilities exist, show the chooser window on quickslot tap
	public static boolean executeDefault(ClassArmor armor, Hero hero) {
		if (!isApplicable(hero)) return false;
		Set<ArmorAbility> actives = activeAbilities(hero);
		if (actives.isEmpty()) return false;

		OmniAbility omni = (OmniAbility) hero.armorAbility;
		armor.usesTargeting = false;
		GameScene.show(new OmniChooseWindow(armor, hero, omni, actives));
		return true;
	}

	//ClassArmor.execute(Hero, String): runs an active summon/tracker action
	public static boolean executeAdditional(ClassArmor armor, Hero hero, String action) {
		if (!isApplicable(hero)) return false;
		ArmorAbility extra = additionalActions(hero).get(action);
		if (extra == null) return false;

		if (!armor.isEquipped(hero) && !RatKing.armorUnworn(hero)) {
			armor.usesTargeting = false;
			GLog.w(Messages.get(ClassArmor.class, "not_equipped"));
		} else if (armor.charge < extra.chargeUse(hero) && !RatKing.supercharge(hero, armor)) {
			armor.usesTargeting = false;
			GLog.w(Messages.get(ClassArmor.class, "low_charge"));
		} else {
			armor.usesTargeting = extra.useTargeting();
			extra.use(armor, hero);
		}
		return true;
	}

	//ItemSlot.updateText: overlays a small icon of the held ability on the Rat King's ClassArmor
	public static Image slotIcon(ItemSlot slot, Item item, BitmapText level) {
		if (!(item instanceof ClassArmor) || !isApplicable(Dungeon.hero())) return null;
		ArmorAbility active = ((OmniAbility) Dungeon.hero().armorAbility).activeAbility();
		if (active == null) return null;

		Image icon = new HeroIcon(active);
		icon.scale.set(0.5f);
		slot.add(icon);
		if (level != null) slot.bringToFront(level);
		return icon;
	}

	//ItemSlot.layout: positions the held-ability icon in the bottom-left of the ClassArmor slot
	public static void layoutSlotIcon(Item item, Image itemIcon, float x, float y, float height) {
		if (item instanceof ClassArmor && itemIcon instanceof HeroIcon) {
			itemIcon.x = x + 1;
			itemIcon.y = y + height - itemIcon.height() - 1;
		}
	}

	//---------------- deferred roll buff for async animation abilities ----------------

	public static class PendingRoll extends Buff {

		{
			actPriority = HERO_PRIO + 1;
		}

		public Class<? extends ArmorAbility> usedAbility;

		@Override
		public boolean act() {
			if (target instanceof Hero && usedAbility != null) {
				ArmorAbility abil = Reflection.newInstance(usedAbility);
				if (abil != null) markAbilityUsed((Hero) target, abil);
			}
			detach();
			return true;
		}

		private static final String USED_ABILITY = "used_ability";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USED_ABILITY, usedAbility);
		}

		@SuppressWarnings("unchecked")
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			usedAbility = (Class<? extends ArmorAbility>) bundle.getClass(USED_ABILITY);
		}
	}

	//---------------- visual transmuting effect between ability icons ----------------

	private static void showTransmuting(Hero hero, ArmorAbility oldAbil, ArmorAbility newAbil) {
		if (hero == null || hero.sprite == null || !hero.sprite.visible || hero.sprite.parent == null) {
			return;
		}
		Image oldImg = oldAbil != null ? new HeroIcon(oldAbil) : new Image();
		Image newImg = new HeroIcon(newAbil);
		hero.sprite.parent.add(new OmniTransmuting(hero, oldImg, newImg));
	}

	private static class OmniTransmuting extends Component {

		private static final float FADE_IN_TIME     = 0.2f;
		private static final float TRANSMUTING_TIME = 1.4f;
		private static final float FADE_OUT_TIME    = 0.4f;
		private static final float ALPHA            = 0.6f;

		private final Char target;
		private final Image oldSprite;
		private final Image newSprite;

		private int phase = 0; //0 fade-in, 1 transmuting, 2 fade-out
		private float duration = FADE_IN_TIME;
		private float passed = 0;

		OmniTransmuting(Char target, Image oldSprite, Image newSprite) {
			this.target = target;
			this.oldSprite = oldSprite;
			this.newSprite = newSprite;

			oldSprite.originToCenter();
			add(oldSprite);
			newSprite.originToCenter();
			add(newSprite);

			oldSprite.alpha(0f);
			newSprite.alpha(0f);
		}

		@Override
		public void update() {
			super.update();
			if (target == null || target.sprite == null) {
				kill();
				return;
			}
			if (passed == 0) {
				oldSprite.x = target.sprite.center().x - oldSprite.width() / 2;
				oldSprite.y = target.sprite.y - oldSprite.height();
				newSprite.x = target.sprite.center().x - newSprite.width() / 2;
				newSprite.y = target.sprite.y - newSprite.height();
			}
			if (phase == 0) {
				oldSprite.alpha(passed / duration * ALPHA);
				oldSprite.scale.set(passed / duration);
			} else if (phase == 1) {
				oldSprite.alpha((TRANSMUTING_TIME - passed) / duration * ALPHA);
				newSprite.alpha(passed / duration * ALPHA);
			} else {
				newSprite.alpha((1 - passed / duration) * ALPHA);
				newSprite.scale.set(1 + passed / duration);
			}
			if ((passed += Game.elapsed) > duration) {
				if (phase == 0) {
					phase = 1;
					duration = TRANSMUTING_TIME;
				} else if (phase == 1) {
					phase = 2;
					duration = FADE_OUT_TIME;
				} else {
					kill();
				}
				passed = 0;
			}
		}
	}

	//---------------- quickslot ability chooser window ----------------

	public static class OmniChooseWindow extends Window {

		private static final int WIDTH = 130;
		private static final float GAP = 2;

		public OmniChooseWindow(ClassArmor armor, Hero hero, OmniAbility omni, Set<ArmorAbility> actives) {
			super();

			IconTitle titlebar = new IconTitle();
			titlebar.icon(new ItemSprite(armor.image(), null));
			titlebar.label(Messages.titleCase(omni.name()));
			titlebar.setRect(0, 0, WIDTH, 0);
			add(titlebar);

			RenderedTextBlock body = PixelScene.renderTextBlock(6);
			body.text(Messages.get(WndChooseAbility.class, "message_no_crown"), WIDTH);
			body.setPos(titlebar.left(), titlebar.bottom() + GAP);
			add(body);

			ArmorAbility held = omni.activeAbility();
			ArrayList<ArmorAbility> list = new ArrayList<>();
			if (held != null) list.add(held);
			list.addAll(actives);

			float pos = body.bottom() + 3 * GAP;
			for (ArmorAbility ability : list) {
				RedButton abilityButton = new RedButton(ability.shortDesc(), 6) {
					@Override
					protected void onClick() {
						hide();
						if (ability.equals(held)) {
							armor.execute(hero, armor.defaultAction());
						} else {
							armor.execute(hero, ability.actionName());
						}
						int slotIdx = Dungeon.hero().quickslot.getSlot(armor);
						if (slotIdx != -1 && armor.usesTargeting) {
							QuickSlotButton.useTargeting(slotIdx);
						}
					}
				};
				abilityButton.leftJustify = true;
				abilityButton.multiline = true;
				abilityButton.setSize(WIDTH - 20, abilityButton.reqHeight() + 2);
				abilityButton.setRect(0, pos, WIDTH - 20, abilityButton.reqHeight() + 2);
				add(abilityButton);

				IconButton abilityInfo = new IconButton(Icons.get(Icons.INFO)) {
					@Override
					protected void onClick() {
						GameScene.show(new OmniInfoWindow(hero, ability));
					}
				};
				abilityInfo.setRect(WIDTH - 20, abilityButton.top() + (abilityButton.height() - 20) / 2, 20, 20);
				add(abilityInfo);

				pos = abilityButton.bottom() + GAP;
			}

			resize(WIDTH, (int) pos);
		}
	}

	private static class OmniInfoWindow extends WndTitledMessage {

		OmniInfoWindow(Hero hero, ArmorAbility ability) {
			super(new HeroIcon(ability), Messages.titleCase(ability.name()), ability.desc());

			LinkedHashMap<Talent, Integer> talents = transferTalents(hero, ability);
			if (talents.isEmpty()) return;

			Ratmogrify.useRatroicEnergy = ability instanceof Ratmogrify;
			TalentsPane.TalentTierPane talentPane = new TalentsPane.TalentTierPane(talents, 4, TalentButton.Mode.INFO);
			talentPane.title.text(Messages.titleCase(Messages.get(WndHeroInfo.class, "talents")));
			talentPane.setRect(0, height + 5, width, talentPane.height());
			add(talentPane);
			resize(width, (int) talentPane.bottom());
		}

		@Override
		protected float targetHeight() {
			return super.targetHeight() - 40;
		}
	}
}
