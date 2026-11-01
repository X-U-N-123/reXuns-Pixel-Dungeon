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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;

import java.util.ArrayList;

public class Goldarrow extends Item {

	private static final String AC_TELEPORT = "teleport";
	private static final String AC_RETURN   = "return";
	private static final String AC_AWARE    = "aware";
	private static final String AC_GOTO     = "goto";

    {
        defaultAction = AC_GOTO;
        image = ItemSpriteSheet.GOLDARROW;
        cursedKnown = levelKnown = true;
        unique = true;
        bones = false;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_TELEPORT);
        actions.add(AC_RETURN);
        actions.add(AC_AWARE);
        actions.add(AC_GOTO);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {

        super.execute(hero, action);
		switch (action){
			case AC_TELEPORT:
				if (Dungeon.branch == 0 && Dungeon.depth <= 25){
					Buff.affect(hero, ElixirOfFeatherFall.FeatherBuff.class, 10f);
					Chasm.heroFall(hero.pos);
					defaultAction = AC_TELEPORT;
				} else GLog.w(Messages.get(this, "subfloor"));
				break;
			case AC_RETURN:
				InterlevelScene.mode = InterlevelScene.Mode.RETURN;
				InterlevelScene.returnDepth = Dungeon.branch == 0 ? Dungeon.depth - 1 : Dungeon.depth;
				InterlevelScene.returnBranch = 0;
				InterlevelScene.returnPos = -2;
				Game.switchScene( InterlevelScene.class );
				defaultAction = AC_RETURN;
				break;
			case AC_AWARE:
				int length = Dungeon.level.length();
				int[] map = Dungeon.level.map;
				boolean[] mapped = Dungeon.level.mapped;
				boolean[] discoverable = Dungeon.level.discoverable;
				for (int i=0; i < length; i++) {

					int terr = map[i];
					if (discoverable[i]) {

						mapped[i] = true;
						if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
							Dungeon.level.discover( i );
						}
					}
				}
				Class<? extends FlavourBuff>[] buffs = new Class[]{Awareness.class, MindVision.class, MagicalSight.class, Foresight.class};
				for (Class<? extends FlavourBuff> buffCls : buffs){
					if (curUser.buff(buffCls) != null) curUser.buff(buffCls).detach();
					else                               Buff.prolong(curUser, buffCls, Short.MAX_VALUE);
				}
				Dungeon.observe();
				Dungeon.hero.checkVisibleMobs();
				BuffIndicator.refreshHero();
				AttackIndicator.updateState();
				defaultAction = AC_AWARE;
				break;
			case AC_GOTO:
				GameScene.selectCell(new CellSelector.Listener() {
					@Override public String prompt() {
						return Messages.get(Goldarrow.class, "where");
					}
					@Override public void onSelect(Integer cell) {
						if (cell == null) return;
						ScrollOfTeleportation.appear(curUser, cell);
						Dungeon.observe();
						AttackIndicator.updateState();

						hero.next();
					}
				});
				defaultAction = AC_GOTO;
				break;
			default: break;
		}
        GameScene.updateFog();
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public float weight(){
        return 0;
    }
}