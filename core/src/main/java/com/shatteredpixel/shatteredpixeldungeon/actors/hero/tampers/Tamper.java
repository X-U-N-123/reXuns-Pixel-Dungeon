/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.tampers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UDisk;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class Tamper {

	public abstract boolean affect(UDisk disk, Hero hero, Mob enemy);

	public boolean canCast( Hero hero ){
		return true;
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public String shortDesc(){
		return Messages.get(this, "short_desc");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	public abstract int icon();

	public static void onTampered(UDisk disk, Hero hero, Mob enemy){
		Invisibility.dispel();
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		disk.spendCharge();
		Talent.onArtifactUsed(hero);
	}

	public static ArrayList<Tamper> getTamperList(Hero xun, int tier){
		ArrayList<Tamper> tampers = new ArrayList<>();

		switch (tier){
			case 1: default: //born and tier 1
				tampers.add(PosTamper.INSTANCE);
				tampers.add(ACCTamper.INSTANCE);
				tampers.add(HPTamper.INSTANCE);
				break;
			case 2: break; //tier 2, 3 and 4
		}
		return tampers;
	}

	public static ArrayList<Class<? extends Tamper>> getAllTampers(){
		ArrayList<Class<? extends Tamper>> tampers = new ArrayList<>();
		tampers.add(PosTamper.class);
		tampers.add(ACCTamper.class);
		tampers.add(HPTamper.class);
		return tampers;
	}
}