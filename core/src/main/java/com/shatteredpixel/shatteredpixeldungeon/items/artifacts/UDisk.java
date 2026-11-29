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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.tampers.Tamper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTamper;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class UDisk extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_UDISK;

		exp = 0;
		levelCap = 10;

		charge = Math.min(level()+3, 10);
		partialCharge = 0;
		chargeCap = Math.min(level()+3, 10);

		defaultAction = AC_MODIFY;
		usesTargeting = true;

		unique = true;
		bones = false;
	}

	public static final String AC_MODIFY = "modify";
	public static final String AC_WARP = "warp";

	@Override
	public ArrayList<String> actions(Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if ((isEquipped( hero ) /*|| hero.hasTalent(Talent.LIGHT_CLOAK)*/)
				&& (!cursed ||  hero.pointsInTalent(Talent.CURSED_POWER) >= 3)
				&& hero.buff(MagicImmune.class) == null)
			actions.add(AC_MODIFY);

		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute(hero, action);

		if (hero.buff(MagicImmune.class) != null) return;

		if (action.equals(AC_MODIFY)) {

			if (!isEquipped(hero) /*&& !hero.hasTalent(Talent.LIGHT_CLOAK)*/) GLog.i( Messages.get(Artifact.class, "need_to_equip") );
			else if (cursed && hero.pointsInTalent(Talent.CURSED_POWER) < 3) GLog.i( Messages.get(this, "cursed") );
			else if (charge <= 0)  GLog.i( Messages.get(this, "no_charge") );
			else {
				WndTamper.info = false;
				GameScene.show(new WndTamper(this, hero));
			}
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new DiskRecharge();
	}

	@Override
	public void charge(Hero target, float amount) {
		if ((cursed && target.pointsInTalent(Talent.CURSED_POWER) < 3) || target.buff(MagicImmune.class) != null) return;

		if (charge < chargeCap) {
			/*if (!isEquipped(target)) amount *= target.pointsInTalent(Talent.LIGHT_CLOAK)/4f;*/
			partialCharge += 0.25f*amount;
			while (partialCharge >= 1f) {
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap){
				partialCharge = 0;
				charge = chargeCap;
			}
			updateQuickslot();
		}
	}

	public void spendCharge(){
		charge--;
		onChargesCost(curUser);
	}

	@Override
	public Item upgrade() {
		chargeCap = Math.min(chargeCap + 1, 10);
		return super.upgrade();
	}

	@Override
	public int value() {
		return 0;
	}

	private void onChargesCost(Hero hero){
		//target hero level is 3*disk level
		int lvlDiffFromTarget = hero.lvl - (level()*3);

		if (lvlDiffFromTarget >= 0) {
			exp += Math.round(10f * Math.pow(1.1f, lvlDiffFromTarget));
		} else {
			exp += Math.round(10f * Math.pow(0.75f, -lvlDiffFromTarget));
		}

		if (exp >= (level() + 1) * 50 && level() < levelCap) {
			upgrade();
			Catalog.countUse(UDisk.class);
			exp -= level() * 50;
			GLog.p(Messages.get(this, "levelup"));
		}
	}

	public boolean canCast(Hero hero, Tamper tamper) {
		return charge > 0 && tamper.canCast(hero);
	}

	private Tamper quickTamper = null;

	public void setQuickTamper(Tamper tamper){
		if (quickTamper == tamper){
			quickTamper = null; //re-assigning the same tamper clears the quick tamper
			if (passiveBuff != null){
				ActionIndicator.clearAction((ActionIndicator.Action) passiveBuff);
			}
		} else {
			quickTamper = tamper;
			if (passiveBuff != null){
				ActionIndicator.setAction((ActionIndicator.Action) passiveBuff);
			}
		}
	}

	private static final String QUICK_CLS = "quick_cls";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (quickTamper != null) bundle.put(QUICK_CLS, quickTamper.getClass());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(QUICK_CLS)){
			Class quickCls = bundle.getClass(QUICK_CLS);
			for (Class<? extends Tamper> tamper : Tamper.getAllTampers())
				if (tamper == quickCls) quickTamper = Reflection.newInstance(tamper);
		}
	}

	public class DiskRecharge extends ArtifactBuff implements ActionIndicator.Action {

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)) {
				if (quickTamper != null) ActionIndicator.setAction(this);
				return true;
			} else {
				return false;
			}
		}

		@Override
		public boolean act() {
			if (charge < chargeCap && !isCursed()) {
				if (Regeneration.regenOn()) {
					float missing = (chargeCap - charge);
					if (level() > 7) missing += 7*(level() - 7)/5f;
					float turnsToCharge = (45 - missing);
					turnsToCharge /= RingOfEnergy.artifactChargeMultiplier(target, this);

					float chargeToGain = (1f / turnsToCharge);
					/*if (!isEquipped(Dungeon.hero))
						chargeToGain *= Dungeon.hero.pointsInTalent(Talent.LIGHT_CLOAK)/4f;*/

					partialCharge += chargeToGain;
				}

				while (partialCharge >= 1) {
					charge++;
					partialCharge --;
					if (charge == chargeCap)
						partialCharge = 0;
				}
			} else partialCharge = 0;

			if (cooldown > 0)
				cooldown --;
			updateQuickslot();
			spend( TICK );
			return true;
		}

		@Override
		public String actionName() {
			return quickTamper.name();
		}

		@Override
		public int actionIcon() {
			return quickTamper.icon() + HeroIcon.TAMPER_OFFSET;
		}

		@Override
		public int indicatorColor() {
			return 0x320170;
		}

		@Override
		public void doAction() {
			if (!canCast(((Hero)target), quickTamper)){
				GLog.w(Messages.get(UDisk.class, "no_tamper"));
				return;
			}
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell == null) return;
					Char ch = Actor.findChar(cell);
					if (!(ch instanceof Mob)){
						Messages.get(UDisk.class, "no_target");
						return;
					}
					quickTamper.affect(UDisk.this, ((Hero)target), (Mob) ch);
				}

				@Override
				public String prompt() {
					return Messages.get(UDisk.class, "prompt");
				}
			});
			if (Dungeon.quickslot.contains(UDisk.this)){
				//disk.targetingSpell = tamper;
				QuickSlotButton.useTargeting(Dungeon.quickslot.getSlot(UDisk.this));
			}
		}
	}
}