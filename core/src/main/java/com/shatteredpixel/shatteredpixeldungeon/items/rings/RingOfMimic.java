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

package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collection;

public class RingOfMimic extends Ring {

	private static final String AC_EXCLUDE = "exclude";

	{
		unique = true;
		bones = false;

		buffClass = Mimic.class;
		icon = ItemSpriteSheet.Icons.SCROLL_TRANSMUTE;
	}

	private Ring mimicRing = null;
	private int time = 0;
	private boolean onCD = false;
	private static final int START_TIME = 30;
	private final ArrayList<Class<? extends Ring>> excluded = new ArrayList<>();

	public Ring mimicRing(){
		return mimicRing;
	}

	public String statsInfo() {
		if (mimicRing != null)
			return Messages.get(this, "desc_effect", mimicRing.trueName()) + mimicRing.statsInfo();
		return "";
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (mimicRing == null || onCD) return null;
		return new ItemSprite.Glowing(0xFFFFFF, 1);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if ((isEquipped( hero ) || hero.hasTalent(Talent.LIGHT_GREED))
				&& hero.buff(MagicImmune.class) == null && hero.hasTalent(Talent.DECIDED_TRANSMUTE))
			actions.add(AC_EXCLUDE);

		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_EXCLUDE)){
			GameScene.show( new WndExclude(excluded));
		}
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {
			if (collect && hero.hasTalent(Talent.LIGHT_GREED)) {
				activate(hero);
			} else if (mimicRing != null) mimicRing.buff.detach();
			return true;
		} else return false;
	}

	@Override
	public boolean collect( Bag container ) {
		if (super.collect(container)){
			if (container.owner instanceof Hero && buff == null
					&& ((Hero) container.owner).hasTalent(Talent.LIGHT_GREED))
				activate(container.owner);
			return true;
		} else return false;
	}

	@Override
	public boolean isKnown(){
		return true;
	}

	@Override
	public void activate( Char ch ) {
		super.activate(ch);
		if (mimicRing != null) mimicRing.activate(ch);
	}

	@Override
	protected void onDetach() {
		if (buff != null){
			buff.detach();
			buff = null;
		}
	}

	@Override
	protected RingBuff buff( ) {
		return new Mimic();
	}

	@Override
	public String status() {
		if (buff != null && !onCD) return Integer.toString(time);
		return super.status();
	}

	public class Mimic extends RingBuff{
		@Override
		public boolean act() {
			if (onCD){
				onCD = false;
				mimicRing.activate(target);
			} else RingOfMimic.this.time--;

			if (RingOfMimic.this.time <= 0){
				if (mimicRing != null) {
					mimicRing.buff.detach();
				}
				Ring oldRing = mimicRing;
				boolean isSimilar;

				if (!((Hero)target).hasTalent(Talent.DECIDED_TRANSMUTE)) excluded.clear();
				while (excluded.size() > 1 + 2 * ((Hero)target).pointsInTalent(Talent.DECIDED_TRANSMUTE))
					excluded.remove(0);

				do {
					isSimilar = false;
					mimicRing = (Ring) Generator.randomUsingDefaults(Generator.Category.RING);
					for (Class<? extends Ring> r : excluded)
						if (r == mimicRing.getClass()) {
							isSimilar = true;
							break;
						}
				} while ((oldRing != null && mimicRing.getClass() == oldRing.getClass())
						|| isSimilar || target.buff(mimicRing.buffClass) != null);
				mimicRing.cursed = false;
				mimicRing.levelKnown = mimicRing.cursedKnown = true;
				mimicRing.level(RingOfMimic.this.level());
				time = START_TIME;

				if (!isEquipped((Hero) target)) {
					spend((float) Math.pow(2, 4 - ((Hero) target).pointsInTalent(Talent.LIGHT_GREED)) * 5 - 1);
					onCD = true;
				} else mimicRing.activate(target);
				GLog.i(Messages.get(RingOfMimic.class, "desc_effect", mimicRing.trueName()));
			}
			updateQuickslot();

			return super.act();
		}

		public void onLevelUp(){
			if (mimicRing != null) mimicRing.level(RingOfMimic.this.level());
		}
	}

	@Override
	public int level() {
		return Dungeon.hero == null ? 0 : Dungeon.hero.lvl/6;
	}

	@Override
	public int buffedLvl() {
		//level isn't affected by buffs/debuffs
		return level();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	private static final String MIMIC_RING = "mimic_ring";
	private static final String TIME       = "time";
	private static final String EXCLUDED_RING = "excluded_ring";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(MIMIC_RING, mimicRing);
		bundle.put(TIME, time);
		ArrayList<Ring> excludedInstance = new ArrayList<>();
		for (Class<? extends Ring> cls : excluded) excludedInstance.add(Reflection.newInstance(cls));
		bundle.put(EXCLUDED_RING, excludedInstance);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		mimicRing = (Ring) bundle.get(MIMIC_RING);
		time = bundle.getInt(TIME);
		for (Ring r : new ArrayList<>((Collection<Ring>) ((Collection<?>) bundle.getCollection(EXCLUDED_RING))))
			excluded.add(r.getClass());
	}

	public static class WndExclude extends Window {
		private static final int WIDTH = 120;

		public WndExclude(final ArrayList<Class<? extends Ring>> excluded){

			IconTitle titlebar = new IconTitle(
					new ItemSprite(ItemSpriteSheet.RING_MIMIC), Messages.get(RingOfMimic.class, "ac_exclude"));
			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );

			RenderedTextBlock text = PixelScene.renderTextBlock(6);
			text.text( Messages.get(this, "text") );
			text.setPos(0, titlebar.bottom()+2);
			text.maxWidth( WIDTH );
			add(text);

			int pos = 0;
			for (Class<? extends Ring> ringCls : (Class<? extends Ring>[])Generator.Category.RING.classes) {

				Ring r = Reflection.newInstance(ringCls);
				r.levelKnown = r.cursedKnown = true;
				r.level(Dungeon.hero.lvl / 6);

				Image im = new Image(Assets.Sprites.ITEM_ICONS);
				im.frame(ItemSpriteSheet.Icons.film.get(r.icon));
				im.scale.set(2f);

				Image target = Icons.get(Icons.TARGET);
				target.visible = false;
				target.alpha(0.5f);
				for (Class<? extends Ring> cls : excluded)
					if (cls == ringCls) {
						target.visible = true;
						break;
					}

				IconButton button = new IconButton(im){
					@Override
					protected void onClick() {
						super.onClick();
						for (Class<? extends Ring> cls : excluded)
							if (cls == ringCls) {
								excluded.remove(cls);
								target.visible = false;
								return;
							}
						if (excluded.size() < 1 + 2*Dungeon.hero.pointsInTalent(Talent.DECIDED_TRANSMUTE)){
							excluded.add(ringCls);
							target.visible = true;
						}
					}

					@Override
					protected String hoverText() {
						return Messages.get(ringCls, "name");
					}

					@Override
					protected boolean onLongClick() {
						showDesc();
						return super.onLongClick();
					}

					@Override
					protected void onRightClick() {
						showDesc();
						super.onRightClick();
					}

					private void showDesc(){
						Image im2 = new Image(Assets.Sprites.ITEM_ICONS);
						im2.frame(ItemSpriteSheet.Icons.film.get(r.icon));
						im2.scale.set(2f);
						GameScene.show(new WndTitledMessage(im2, Messages.get(ringCls, "name"), r.statsInfo()));
					}
				};
				button.setRect(2 + pos % 120, text.bottom() + 3 + (pos / 120)*20, 16, 16);
				target.x = button.left();
				target.y = button.top();
				pos += 20;

				add(button);
				add(target);
			}
			resize(WIDTH, (int)text.bottom() + 40);
		}
	}
}