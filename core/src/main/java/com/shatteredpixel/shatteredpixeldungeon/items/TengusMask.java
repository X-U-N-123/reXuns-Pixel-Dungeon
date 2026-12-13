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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Capitalism;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hypnosis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MobDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Phantom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RockFallBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrapChoose;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WhirlpoolBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseSubclass;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

import java.util.ArrayList;

public class TengusMask extends Item {

	private static final String AC_WEAR	= "WEAR";
	
	{
		stackable = false;
		image = ItemSpriteSheet.MASK;

		defaultAction = AC_WEAR;

		unique = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_WEAR );
		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_WEAR )) {
			
			curUser = hero;

			GameScene.show( new WndChooseSubclass( this, hero ) );
			
		}
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	public void choose( HeroSubClass way ) {

		detach( curUser.belongings.backpack );
		Catalog.countUse( getClass() );
		
		curUser.spend( Actor.TICK );
		curUser.busy();
		
		curUser.subClass = way;
		Talent.initSubclassTalents(curUser);

		switch (way){
			case ASSASSIN:
				if (curUser.invisible > 0) Buff.affect(curUser, Preparation.class); break;
			case PHANTOM:
				ActionIndicator.setAction(Buff.affect(curUser, Phantom.class)); break;
			case WAVECHASER:
				ActionIndicator.setAction(Buff.affect(curUser, WhirlpoolBuff.class)); break;
			case TRAPPER:
				ActionIndicator.setAction(Buff.affect(curUser, TrapChoose.class)); break;
			case ROCKSY:
				Buff.affect(curUser, RockFallBuff.class); break;
			case INCUBUS:
				ActionIndicator.setAction(Buff.affect(curUser, Hypnosis.class)); break;
			case PLAGUEGOD:
				if (curUser.buff(Poison.class) != null) curUser.needsIncomingDOTUpdate = true; break;
			case POACHER:
				for (Char c : Actor.chars())
					if (c.alignment == Char.Alignment.ALLY && c.buff(Bleeding.class) != null)
						c.needsIncomingDOTUpdate = true;
				break;
			case CAPITALIST:
				ActionIndicator.setAction(Buff.affect(curUser, Capitalism.class)); break;
			case DISGUISER:
				ActionIndicator.setAction(Buff.affect(curUser, MobDisguise.class)); break;
			default: break;
		}
		
		curUser.sprite.operate( curUser.pos );
		Sample.INSTANCE.play( Assets.Sounds.MASTERY );
		
		Emitter e = curUser.sprite.centerEmitter();
		e.pos(e.x-2, e.y-6, 4, 4);
		e.start(Speck.factory(Speck.MASK), 0.05f, 20);
		GLog.p( Messages.get(this, "used"));
		
	}
		}
