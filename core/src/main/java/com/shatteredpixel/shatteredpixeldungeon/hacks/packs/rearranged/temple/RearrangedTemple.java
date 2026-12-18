package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.watabou.noosa.Image;
import java.util.ArrayList;

public class RearrangedTemple extends ContentPack {
	static final String DIR = "sprites/packs/rearranged_temple/";
	public String id(){ return "rearranged_temple"; }
	public Image icon(){ return new Image(DIR+"new_sentry.png",0,0,8,15); }
	public ArrayList<LibraryCatalog.Section> sections(){ return new ArrayList<>(); }

	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new TempleBranch());
		return out;
	}
}
