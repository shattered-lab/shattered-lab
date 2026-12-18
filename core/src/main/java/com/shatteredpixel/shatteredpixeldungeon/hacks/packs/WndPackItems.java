/*
 * Shattered Lab
 * Items of one content pack, by section; tapping one opens it like a library shelf (take it).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.WndLibraryItem;
import com.shatteredpixel.shatteredpixeldungeon.hacks.WndPick;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

import java.util.ArrayList;

public class WndPackItems extends WndPick {

	private final ArrayList<Item> samples;
	private final ArrayList<LibraryCatalog.Maker> makers;

	public WndPackItems(ContentPack pack){
		this(pack, new ArrayList<WndPick.Entry>(), new ArrayList<Item>(), new ArrayList<LibraryCatalog.Maker>());
	}

	private WndPackItems(ContentPack pack, ArrayList<WndPick.Entry> entries,
						 ArrayList<Item> samples, ArrayList<LibraryCatalog.Maker> makers){
		super(fill(pack, entries, samples, makers), entries);
		this.samples = samples;
		this.makers = makers;
	}

	//fills the lists, returns the window title; entry i matches samples[i] (null for section titles)
	private static String fill(ContentPack pack, ArrayList<WndPick.Entry> entries,
							   ArrayList<Item> samples, ArrayList<LibraryCatalog.Maker> makers){
		for (LibraryCatalog.Section s : pack.sections()){
			entries.add(new WndPick.Entry(Messages.get(pack, s.key)));
			samples.add(null);
			makers.add(null);
			for (ArrayList<LibraryCatalog.Maker> row : s.rows){
				for (LibraryCatalog.Maker m : row){
					Item i = m.make();
					if (i == null) continue;
					entries.add(new WndPick.Entry(new ItemSprite(i), Messages.titleCase(i.name())));
					samples.add(i);
					makers.add(m);
				}
			}
		}
		return pack.title();
	}

	@Override
	protected void onPick(int index) {
		if (samples.get(index) == null) return;
		GameScene.show(new WndLibraryItem(samples.get(index), makers.get(index)));
	}
}
