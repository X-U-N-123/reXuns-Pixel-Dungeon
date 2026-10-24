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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class EvasionModifier extends FlavourBuff {

	public float scale = 1f;

	@Override
	public String desc() {
		return Messages.get(this, "desc", scale, dispTurns());
	}

	@Override
	public int icon() {
		return BuffIndicator.INVERT_MARK;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0, 0, 1);
	}

	public static final String SCALE = "scale";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SCALE, scale);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		scale = bundle.getFloat(SCALE);
	}

	//returns true if already have the same evasion modifier
	public static boolean foundAffect(Char ch, float scale, float time){
		for (EvasionModifier e : ch.buffs(EvasionModifier.class)) {
			if (e.scale == scale) {
				e.spend(time);
				return true;
			}
		}
		Buff.affect(ch, EvasionModifier.class, time).scale = scale;
		return false;
	}

	public static boolean foundProlong(Char ch, float scale, float time){
		for (EvasionModifier e : ch.buffs(EvasionModifier.class)) {
			if (e.scale == scale) {
				if (e.cooldown() <= time) {
					e.timeToNow();
					e.spend(time);
				}
				return true;
			}
		}
		Buff.prolong(ch, EvasionModifier.class, time).scale = scale;
		return false;
	}
}