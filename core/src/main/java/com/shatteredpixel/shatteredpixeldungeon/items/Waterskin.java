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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.UnRealTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.VialOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;

import java.util.ArrayList;

public class Waterskin extends Item {

	private static final int MAX_VOLUME	= 20;

	private static final String AC_DRINK = "DRINK";
    private static final String AC_ID    = "IDENTIFY";

	private static final float TIME_TO_DRINK = 1f;

	private static final String TXT_STATUS	= "%d/%d";

    {
		image = ItemSpriteSheet.WATERSKIN;

		defaultAction = AC_DRINK;

		unique = true;
	}

	private int volume = 0;

	private static final String VOLUME	= "volume";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( VOLUME, volume );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		volume	= bundle.getInt( VOLUME );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (volume > 0) {
			actions.add( AC_DRINK );
		}
        if (hero.hasTalent(Talent.BLOOD_INTUITION) && hero.buff(Invulnerability.class) == null
				&& hero.heroClass != HeroClass.WRAITH){
            actions.add( AC_ID );
        }
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {

		super.execute( hero, action );

        switch (action) {
            case AC_DRINK:

			if (volume > 0) {

				float missingHealthPercent = 1f - (hero.HP / (float) hero.HT);

				//each drop is worth 5% of total health
				float dropsNeeded = missingHealthPercent / 0.05f;

				//we are getting extra heal value, scale back drops needed accordingly
				if (dropsNeeded > 1.01f && VialOfBlood.delayBurstHealing()) {
					dropsNeeded /= VialOfBlood.totalHealMultiplier();
				}

				//trimming off 0.01 drops helps with floating point errors
				int dropsToConsume = (int) Math.ceil(dropsNeeded - 0.01f);
				dropsToConsume = (int) GameMath.gate(1, dropsToConsume, volume);

				if (Dewdrop.consumeDew(dropsToConsume, hero, true)) {
					volume -= dropsToConsume;
					Catalog.countUses(Dewdrop.class, dropsToConsume);

					hero.spend(TIME_TO_DRINK);
					hero.busy();

					Sample.INSTANCE.play(Assets.Sounds.DRINK);
					hero.sprite.operate(hero.pos);

					updateQuickslot();
				}

			} else {
				GLog.w(Messages.get(this, "empty"));
			}

                break;
            case AC_ID:
				int dmg = hero.lvl / (1 + hero.pointsInTalent(Talent.BLOOD_INTUITION))
						+ 7 - 2 * hero.pointsInTalent(Talent.BLOOD_INTUITION);

                if (hero.HP + hero.shielding() <= dmg || hero.buff(Invulnerability.class) != null) {
                    GLog.w(Messages.get(this, "no_enough_hp"));
                    return;
                }

                GameScene.selectItem(new WndBag.ItemSelector() {
                    @Override
                    public String textPrompt() {
                        return Messages.get(this, "prompt");
                    }

                    @Override
                    public boolean itemSelectable(Item item) {
                        return item instanceof EquipableItem && !item.isIdentified();
                    }

                    @Override
                    public void onSelect(Item item) {
                        if (item == null) return;

                        ScrollOfIdentify.IDItem(item);
                        Buff.affect(hero, UnRealTracker.class).damage = dmg;
                        hero.damage(dmg, this);
                        Sample.INSTANCE.play(Assets.Sounds.CURSED);
                        hero.sprite.operate(hero.pos);
                        hero.sprite.emitter().burst(ShadowParticle.CURSE, 6 - hero.pointsInTalent(Talent.BLOOD_INTUITION));
                        hero.spendAndNext(Actor.TICK);
                    }
                });
                break;
		}
    }

	@Override
	public String info() {
		String info = super.info();

		if (volume == 0){
			info += "\n\n" + Messages.get(this, "desc_water");
		} else {
			info += "\n\n" + Messages.get(this, "desc_heal");
		}

		if (isFull()){
			info += "\n\n" + Messages.get(this, "desc_full");
		}

		return info;
	}

	public void empty() {
		volume = 0;
		updateQuickslot();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public boolean isFull() {
		return volume >= MAX_VOLUME;
	}

	public void collectDew( int Quantity ) {

		GLog.i( Messages.get(this, "collected") );
		volume += Quantity;
		if (volume >= MAX_VOLUME) {
			volume = MAX_VOLUME;
			GLog.p( Messages.get(this, "full") );
		}

		updateQuickslot();
	}

	@Override
	protected void onThrow(int cell) {
		super.onThrow(cell);
		if (Dungeon.hero.hasTalent(Talent.FLASH) && Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.buff(FlashCooldown.class) == null && Actor.findChar(cell) == null
				&& Dungeon.level.distance(Dungeon.hero.pos, cell) <= 2 + Dungeon.hero.pointsInTalent(Talent.FLASH)

				&& ScrollOfTeleportation.teleportToLocation(Dungeon.hero, cell)){
			Buff.prolong(Dungeon.hero, FlashCooldown.class, 100);

		} else if (Dungeon.hero.hasTalent(Talent.INFERNO) && Dungeon.hero.buff(InfernoCooldown.class) == null){
			GameScene.add(Blob.seed(cell, 10 * Dungeon.hero.pointsInTalent(Talent.INFERNO), Inferno.class));
			Buff.prolong(Dungeon.hero, InfernoCooldown.class, 50);
			if (Dungeon.level.heroFOV[cell]) Sample.INSTANCE.play(Assets.Sounds.GAS);
		}
	}

	public void fill() {
		volume = MAX_VOLUME;
		updateQuickslot();
	}

	@Override
	public String status() {
		return Messages.format( TXT_STATUS, volume, MAX_VOLUME );
	}

	public static class InfernoCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.0f, 0.0f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	}
	public static class FlashCooldown extends FlavourBuff {
		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.67f, 0.67f, 0);
		}
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 100); }
	}
}