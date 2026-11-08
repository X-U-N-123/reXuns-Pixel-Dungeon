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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.pillager;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class CoinBombard extends ArmorAbility {

	{
		baseChargeUse = 35;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		if (target == null) return;

		Ballistica route = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);

		if (route.collisionPos == hero.pos){
			GLog.w(Messages.get(this, "self_target"));
			return;
		}

		armor.charge -= chargeUse( hero );
		Item.updateQuickslot();

		hero.sprite.attack(route.collisionPos);
		Sample.INSTANCE.play(Assets.Sounds.GOLD);

		((MissileSprite)hero.sprite.parent.recycle( MissileSprite.class )).
			reset(hero.pos, route.collisionPos, new CoinVFX(), ()->{

				CellEmitter.center( route.collisionPos ).burst( Speck.factory( Speck.COIN ), 6 );
				Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);

				for (int i : PathFinder.NEIGHBOURS9) {
					Char ch = Actor.findChar(i + route.collisionPos);

					if (i == 0) {
						if (ch == null) Dungeon.level.pressCell(route.collisionPos);
						else Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
					}
					if (ch == null || ch.alignment == Char.Alignment.ALLY) continue;

					if (hero.hasTalent(Talent.LOOT_PILLAGE))
						Buff.prolong(ch, LootTracker.class, hero.pointsInTalent(Talent.LOOT_PILLAGE) - 1);

					ch.damage(Random.NormalIntRange(25, 40 + 10*hero.pointsInTalent(Talent.CRUSH_GOLD)), CoinBombard.this);

					if (ch.isAlive()) {
						Buff.affect(ch, Vertigo.class, 15);
						if (hero.hasTalent(Talent.STUNNING))
							Buff.affect(ch, Paralysis.class, 3f * hero.pointsInTalent(Talent.STUNNING));

					} else if (Dungeon.hero.hasTalent(Talent.MYSTICAL_COIN)){
						ArtifactRecharge recharge = Buff.affect(hero, ArtifactRecharge.class);
						recharge.ignoreHolyTome = false;
						recharge.ignoreHornOfPlenty = false;
						recharge.extend(Dungeon.hero.pointsInTalent(Talent.MYSTICAL_COIN));
					}
				}

				hero.spendAndNext(1f);
			});
	}

	@Override
	public int icon() {
		return HeroIcon.BOMBARD;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.CRUSH_GOLD, Talent.LOOT_PILLAGE, Talent.MYSTICAL_COIN, Talent.STUNNING, Talent.HEROIC_ENERGY};
	}

	public static class CoinVFX extends Item{{image = ItemSpriteSheet.SINGLE_GOLD;}}

	public static class LootTracker extends FlavourBuff{{actPriority = BUFF_PRIO - 1;}}
}