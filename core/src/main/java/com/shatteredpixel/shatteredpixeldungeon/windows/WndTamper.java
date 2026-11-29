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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.tampers.Tamper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UDisk;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class WndTamper extends Window {

	protected static final int WIDTH    = 120;

	public static boolean info = false;

	public static int BTN_SIZE = 20;

	public WndTamper(UDisk disk, Hero xun){

		IconTitle title;
		if (!info){
			title = new IconTitle(new ItemSprite(disk), Messages.titleCase(Messages.get(this, "cast_title")));
		} else {
			title = new IconTitle(Icons.INFO.get(), Messages.titleCase(Messages.get(this, "info_title")));
		}

		title.setRect(0, 0, WIDTH, 0);
		add(title);

		IconButton btnInfo = new IconButton(info ? new ItemSprite(disk) : Icons.INFO.get()){
			@Override
			protected void onClick() {
				info = !info;
				GameScene.show(new WndTamper(disk, xun));
				hide();
			}
		};
		btnInfo.setRect(WIDTH-16, 0, 16, 16);
		add(btnInfo);

		RenderedTextBlock msg;
		if (info){
			msg = PixelScene.renderTextBlock( Messages.get( this, "info_desc"), 6);
		} else if (DeviceCompat.isDesktop()){
			msg = PixelScene.renderTextBlock( Messages.get( this, "cast_desc_desktop"), 6);
		} else {
			msg = PixelScene.renderTextBlock( Messages.get( this, "cast_desc_mobile"), 6);
		}
		msg.maxWidth(WIDTH);
		msg.setPos(0, title.bottom()+4);
		add(msg);

		int top = (int)msg.bottom()+4;

		for (int i = 1; i <= 2; i++) {

			ArrayList<Tamper> spells = Tamper.getTamperList(xun, i);

			if (!spells.isEmpty() && i != 1){
				top += BTN_SIZE + 2;
				ColorBlock sep = new ColorBlock(WIDTH, 1, 0xFF000000);
				sep.y = top;
				add(sep);
				top += 3;
			}

			ArrayList<IconButton> spellBtns = new ArrayList<>();

			for (Tamper tamper : spells) {
				IconButton spellBtn = new TamperButton(tamper, disk);
				add(spellBtn);
				spellBtns.add(spellBtn);
			}

			int dist = 14;
			int left = (dist / 2) + (WIDTH - spellBtns.size() * (BTN_SIZE + dist)) / 2;
			int a = 0;
			while (a < spellBtns.size()){
				dist -= 2;
				left += spellBtns.size() - 1;
				a++;
			}

			for (IconButton btn : spellBtns) {
				btn.setRect(left, top, BTN_SIZE, BTN_SIZE);
				left += btn.width() + dist;
			}

		}

		resize(WIDTH, top + BTN_SIZE);

		//if we are on mobile, offset the window down to just above the toolbar
		if (SPDSettings.interfaceSize() != 2){
			offset(0, (GameScene.uiCamera.height/2 - 30 - height/2));
		}

	}

	public class TamperButton extends IconButton {

		Tamper tamper;
		UDisk disk;

		NinePatch bg;

		public TamperButton(Tamper tamper, UDisk disk){
			super(new HeroIcon(tamper));

			this.tamper = tamper;
			this.disk = disk;

			if (!tamper.canCast(Dungeon.hero)) icon.alpha( 0.3f );

			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
		}

		@Override
		protected void onPointerUp() {
			super.onPointerUp();
			if (!disk.canCast(Dungeon.hero, tamper)){
				icon.alpha( 0.3f );
			}
		}

		@Override
		protected void layout() {
			super.layout();

			if (bg != null) {
				bg.size(width, height);
				bg.x = x;
				bg.y = y;
			}
		}

		private String desc( Tamper tamper ){
			String desc = tamper.desc();
			if (Dungeon.isChallenged(Challenges.X_U_NS_POWER))
				desc += "\n\n" + Messages.get(Item.class, "class_name", tamper.getClass().getSimpleName());
			return desc;
		}

		@Override
		protected void onClick() {
			if (info){
				GameScene.show(new WndTitledMessage(new HeroIcon(tamper), Messages.titleCase(tamper.name()), desc(tamper)));
			} else {
				hide();

				if(!disk.canCast(Dungeon.hero, tamper)){
					GLog.w(Messages.get(UDisk.class, "no_tamper"));
				} else {
					GameScene.selectCell(new CellSelector.Listener() {
						@Override
						public void onSelect(Integer cell) {
							if (cell == null) return;
							Char ch = Actor.findChar(cell);
							if (!(ch instanceof Mob)){
								Messages.get(UDisk.class, "no_target");
								return;
							}
							tamper.affect(disk, Dungeon.hero, (Mob) ch);
						}

						@Override
						public String prompt() {
							return Messages.get(UDisk.class, "prompt");
						}
					});
					if (Dungeon.quickslot.contains(disk)){
						//disk.targetingSpell = tamper;
						QuickSlotButton.useTargeting(Dungeon.quickslot.getSlot(disk));
					}
				}
			}
		}
		@Override
		protected boolean onLongClick() {
			hide();
			disk.setQuickTamper(tamper);
			return true;
		}

		@Override
		protected void onRightClick() {
			super.onRightClick();
			RightClickMenu r = new RightClickMenu(new Image(icon),
					Messages.titleCase(tamper.name()),
					Messages.get(WndTamper.class, "cast"),
					Messages.get(WndTamper.class, "info"),
					Messages.get(WndTamper.class, "quick_cast")){
				@Override
				public void onSelect(int index) {
					switch (index){
						default:
							//do nothing
							break;
						case 0:
							hide();
							if (!disk.canCast(Dungeon.hero, tamper)){
								GLog.w(Messages.get(UDisk.class, "no_tamper"));
							} else {
								GameScene.selectCell(new CellSelector.Listener() {
									@Override
									public void onSelect(Integer cell) {
										if (cell == null) return;
										Char ch = Actor.findChar(cell);
										if (!(ch instanceof Mob)){
											Messages.get(UDisk.class, "no_target");
											return;
										}
										tamper.affect(disk, Dungeon.hero, (Mob) ch);
									}

									@Override
									public String prompt() {
										return Messages.get(UDisk.class, "prompt");
									}
								});
								if (Dungeon.quickslot.contains(disk)){
									//disk.targetingSpell = tamper;
									QuickSlotButton.useTargeting(Dungeon.quickslot.getSlot(disk));
								}
							}
							break;
						case 1:
							GameScene.show(new WndTitledMessage(new HeroIcon(tamper), Messages.titleCase(tamper.name()), desc(tamper)));
							break;
						case 2:
							hide();
							disk.setQuickTamper(tamper);
							break;
					}
				}
			};
			parent.addToFront(r);
			r.camera = camera();
			PointF mousePos = PointerEvent.currentHoverPos();
			mousePos = camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
			r.setPos(mousePos.x-3, mousePos.y-3);
		}

		@Override
		protected String hoverText() {
			return "_" + Messages.titleCase(tamper.name()) + "_\n" + tamper.shortDesc();
		}
	}
}