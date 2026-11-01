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
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BinaryIconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.input.GameAction;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Rangefinder extends Item {

	private static final String AC_TARGET   = "target";
	private static final String AC_DIST     = "dist";
	private static final String AC_CONE     = "cone";

	{
		defaultAction = AC_TARGET;
		image = ItemSpriteSheet.RANGEFINDER;
		cursedKnown = levelKnown = true;
		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_TARGET);
		actions.add(AC_DIST);
		actions.add(AC_CONE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		switch (action){
			case AC_TARGET:
				if (TargetWindow.remember) GameScene.selectCell(targetor);
				else GameScene.show(new TargetWindow());
				defaultAction = AC_TARGET;
				break;
			case AC_DIST:
				if (DistWindow.remember) GameScene.selectCell(distance);
				else GameScene.show(new DistWindow());
				defaultAction = AC_DIST;
				break;
			case AC_CONE:
				if (lastBallistica == null) {
					GLog.w(Messages.get(this, "center"));
					return;
				}
				else GameScene.show(new ConeWindow());
				defaultAction = AC_CONE;
			default: break;
		}
	}

	private static final int GAP = 2;
	private static final int WIDTH = 120;

	private static Ballistica lastBallistica = null;

	private static int projectileProp = 0;
	private static final boolean[] propList = new boolean[]{false, false, false, false};
	public static class TargetWindow extends Window {
		private static boolean remember = false;

		public TargetWindow(){
			int WIDTH = 120;

			float btnSpace = WIDTH / 4f;

			RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "title")), 9);
			title.hardlight(TITLE_COLOR);
			title.setPos((WIDTH-title.width())/2, GAP);
			title.maxWidth(WIDTH - GAP * 2);
			add(title);

			RenderedTextBlock desc = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "desc")), 6);
			desc.maxWidth(WIDTH);
			desc.setPos(0, title.bottom() + 3);
			add(desc);

			BinaryIconButton targetBtn = new BinaryIconButton(Icons.STOP_TARGET.get(), Icons.CROSS_TARGET.get(), propList[0]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[0] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_1;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "stop_target")
							: Messages.get(TargetWindow.class, "cross_target");
				}
			};
			targetBtn.setRect((btnSpace - 16) / 2f, desc.bottom() + GAP, 16, 16);
			add(targetBtn);

			BinaryIconButton charsBtn = new BinaryIconButton(Icons.STOP_CHARS.get(), Icons.CROSS_CHARS.get(), propList[1]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[1] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_2;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "stop_chars")
							: Messages.get(TargetWindow.class, "cross_chars");
				}
			};
			charsBtn.setRect(targetBtn.left() + btnSpace, targetBtn.top(), 16, 16);
			add(charsBtn);

			BinaryIconButton solidBtn = new BinaryIconButton(Icons.STOP_SOLID.get(), Icons.CROSS_SOLID.get(), propList[2]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[2] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_3;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "stop_solid")
							: Messages.get(TargetWindow.class, "cross_solid");
				}
			};
			solidBtn.setRect(charsBtn.left() + btnSpace, targetBtn.top(), 16, 16);
			add(solidBtn);

			BinaryIconButton softSolidBtn = new BinaryIconButton(Icons.IGNORE_SOFT_SOLID.get(), Icons.STOP_SOFT_SOLID.get(), propList[3]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[3] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_4;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "ignore_soft_solid")
							: Messages.get(TargetWindow.class, "stop_soft_solid");
				}
			};
			softSolidBtn.setRect(solidBtn.left() + btnSpace, targetBtn.top(), 16, 16);
			add(softSolidBtn);

			CheckBox rememberBox = new CheckBox(Messages.get(Rangefinder.class, "remember")){
				@Override
				protected void onClick() {
					super.onClick();
					remember = checked();
				}
			};
			rememberBox.setRect(0, targetBtn.bottom() + GAP, WIDTH, 16);
			add(rememberBox);

			RedButton sureBtn = new RedButton(Messages.get(Rangefinder.class, "ac_target")) {
				@Override
				protected void onClick() {
					hide();
					projectileProp = 0;
					for (int i = 0; i < propList.length; i++){
						if (propList[i]) projectileProp |= (int)Math.pow(2, i);
					}
					GameScene.selectCell(targetor);
				}
			};
			sureBtn.setRect(0, rememberBox.bottom() + GAP, WIDTH, 16);
			add(sureBtn);

			resize(WIDTH, (int)sureBtn.bottom() + 1);
		}
	}

	private static final CellSelector.Listener targetor = new CellSelector.Listener() {
		@Override public String prompt() {
			return Messages.get(TargetWindow.class, "target");
		}
		@Override public void onSelect(Integer cell) {
			if (cell == null) return;
			if (cell == Dungeon.hero.pos) TargetWindow.remember = false;
			lastBallistica = new Ballistica(curUser.pos, cell, projectileProp);
			curUser.sprite.attack(cell);
			for (int i : lastBallistica.path){
				if (i == lastBallistica.collisionPos)
					GameScene.targetedCell(i, Window.XUN_COLOR, -1);
				GameScene.checkedCell(i, curUser.pos);
			}
			Sample.INSTANCE.play(Assets.Sounds.SCAN);
		}
	};

	private static float radius = 1f;
	private static float degree = 360f;
	public static class ConeWindow extends Window {

		public ConeWindow(){

			float btnSpace = WIDTH / 4f;

			RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "title")), 9);
			title.hardlight(TITLE_COLOR);
			title.setPos((WIDTH-title.width())/2, GAP);
			title.maxWidth(WIDTH - GAP * 2);
			add(title);

			RenderedTextBlock desc = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "desc")), 6);
			desc.maxWidth(WIDTH);
			desc.setPos(0, title.bottom() + 3);
			add(desc);

			RedButton radiusButton = new RedButton(Messages.get(ConeWindow.class, "radius_button", radius)) {
				@Override
				protected void onClick() {
					Game.runOnRenderThread(() ->GameScene.show(new WndTextInput(
							Messages.get(ConeWindow.class, "radius_title"), Messages.get(ConeWindow.class, "radius_desc"),
							Float.toString(radius),
							Short.MAX_VALUE, false, Messages.get(ConeWindow.class, "confirm"),
							Messages.get(ConeWindow.class, "cancel")) {
						@Override
						public void onSelect(boolean check, String text) {
							if (check && text.matches("^\\d+(\\.\\d+)$|(^[1-9]\\d*$)")) {
								radius = Float.parseFloat(text);
								text(Messages.get(ConeWindow.class, "radius_button", radius));
							}
						}
					}));
					super.onClick();
				}
			};
			radiusButton.setRect(0, desc.bottom() + GAP, WIDTH, 16);
			add(radiusButton);

			RedButton degreeButton = new RedButton(Messages.get(ConeWindow.class, "degree_button", degree)) {
				@Override
				protected void onClick() {
					Game.runOnRenderThread(() ->GameScene.show(new WndTextInput(
							Messages.get(ConeWindow.class, "degree_title"), Messages.get(ConeWindow.class, "degree_desc"),
							Float.toString(degree),
							Short.MAX_VALUE, false, Messages.get(ConeWindow.class, "confirm"),
							Messages.get(ConeWindow.class, "cancel")) {
						@Override
						public void onSelect(boolean check, String text) {
							if (check && text.matches("^\\d+(\\.\\d+)$|(^[1-9]\\d*$)")) {
								degree = Math.min(Float.parseFloat(text), 360f);
								text(Messages.get(ConeWindow.class, "degree_button", degree));
							}
						}
					}));
					super.onClick();
				}
			};
			degreeButton.setRect(0, radiusButton.bottom() + GAP, WIDTH, 16);
			add(degreeButton);

			BinaryIconButton targetBtn = new BinaryIconButton(Icons.STOP_TARGET.get(), Icons.CROSS_TARGET.get(), propList[0]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[0] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_1;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "stop_target")
							: Messages.get(TargetWindow.class, "cross_target");
				}
			};
			targetBtn.setRect((btnSpace - 16) / 2f, degreeButton.bottom() + GAP, 16, 16);
			add(targetBtn);

			BinaryIconButton charsBtn = new BinaryIconButton(Icons.STOP_CHARS.get(), Icons.CROSS_CHARS.get(), propList[1]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[1] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_2;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "stop_chars")
							: Messages.get(TargetWindow.class, "cross_chars");
				}
			};
			charsBtn.setRect(targetBtn.left() + btnSpace, targetBtn.top(), 16, 16);
			add(charsBtn);

			BinaryIconButton solidBtn = new BinaryIconButton(Icons.STOP_SOLID.get(), Icons.CROSS_SOLID.get(), propList[2]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[2] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_3;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "stop_solid")
							: Messages.get(TargetWindow.class, "cross_solid");
				}
			};
			solidBtn.setRect(charsBtn.left() + btnSpace, targetBtn.top(), 16, 16);
			add(solidBtn);

			BinaryIconButton softSolidBtn = new BinaryIconButton(Icons.IGNORE_SOFT_SOLID.get(), Icons.STOP_SOFT_SOLID.get(), propList[3]){
				@Override
				protected void onClick() {
					super.onClick();
					propList[3] = checked();
				}

				@Override
				public GameAction keyAction() {
					return SPDAction.QUICKSLOT_4;
				}

				@Override
				protected String hoverText() {
					return checked() ?
							Messages.get(TargetWindow.class, "ignore_soft_solid")
							: Messages.get(TargetWindow.class, "stop_soft_solid");
				}
			};
			softSolidBtn.setRect(solidBtn.left() + btnSpace, targetBtn.top(), 16, 16);
			add(softSolidBtn);

			RedButton sureBtn = new RedButton(Messages.get(Rangefinder.class, "ac_cone")) {
				@Override
				protected void onClick() {
					hide();
					projectileProp = 0;
					for (int i = 0; i < propList.length; i++){
						if (propList[i]) projectileProp |= (int)Math.pow(2, i);
					}
					ConeAOE cone = new ConeAOE(lastBallistica, radius, degree, projectileProp);
					for (int i : cone.cells) GameScene.checkedCell(i, lastBallistica.sourcePos);
					Sample.INSTANCE.play(Assets.Sounds.SCAN);
				}
			};
			sureBtn.setRect(0, softSolidBtn.bottom() + GAP, WIDTH, 16);
			add(sureBtn);

			resize(WIDTH, (int)sureBtn.bottom() + 1);
		}
	}

	private static final CellSelector.Listener cone = new CellSelector.Listener() {
		@Override public String prompt() {
			return Messages.get(TargetWindow.class, "target");
		}
		@Override public void onSelect(Integer cell) {
			if (cell == null) return;
			if (cell == Dungeon.hero.pos) TargetWindow.remember = false;
			lastBallistica = new Ballistica(curUser.pos, cell, projectileProp);
			curUser.sprite.attack(cell);
			for (int i : lastBallistica.path){
				if (i == lastBallistica.collisionPos)
					GameScene.targetedCell(i, Window.XUN_COLOR, -1);
				GameScene.checkedCell(i, curUser.pos);
			}
			Sample.INSTANCE.play(Assets.Sounds.SCAN);
		}
	};

	private static Mode mode;
	private enum Mode {MANHATTAN, PYTHAGOREAN, WALK}
	public static class DistWindow extends Window {
		private static boolean remember = false;

		private final CheckBox manhattanBox;
		private final CheckBox pythagoreanBox;
		private final CheckBox walkBox;
		public DistWindow(){
			int WIDTH = 120;

			//曼哈顿距离、行走距离、勾股距离
			RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(Rangefinder.class, "ac_dist")), 9);
			title.hardlight(TITLE_COLOR);
			title.setPos((WIDTH-title.width())/2, GAP);
			title.maxWidth(WIDTH - GAP * 2);
			add(title);

			RenderedTextBlock desc = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "desc")), 6);
			desc.maxWidth(WIDTH);
			desc.setPos(0, title.bottom() + 3);
			add(desc);

			manhattanBox = new CheckBox(Messages.get(this, "manhattan")){
				@Override
				protected void onClick() {
					super.onClick();
					mode = Mode.MANHATTAN;
					pythagoreanBox.checked(false);
					walkBox.checked(false);
				}
			};
			manhattanBox.setRect(0, desc.bottom() + GAP, WIDTH, 16);
			add(manhattanBox);

			pythagoreanBox = new CheckBox(Messages.get(this, "pythagorean")){
				@Override
				protected void onClick() {
					super.onClick();
					mode = Mode.PYTHAGOREAN;
					manhattanBox.checked(false);
					walkBox.checked(false);
				}
			};
			pythagoreanBox.setRect(0, manhattanBox.bottom() + GAP, WIDTH, 16);
			add(pythagoreanBox);

			walkBox = new CheckBox(Messages.get(this, "walk")){
				@Override
				protected void onClick() {
					super.onClick();
					mode = Mode.WALK;
					manhattanBox.checked(false);
					pythagoreanBox.checked(false);
				}
			};
			walkBox.setRect(0, pythagoreanBox.bottom() + GAP, WIDTH, 16);
			add(walkBox);

			CheckBox rememberBox = new CheckBox(Messages.get(Rangefinder.class, "remember")){
				@Override
				protected void onClick() {
					super.onClick();
					remember = checked();
				}
			};
			rememberBox.setRect(0, walkBox.bottom() + GAP, WIDTH / 2 - 1, 16);
			add(rememberBox);

			RedButton sureBtn = new RedButton(Messages.get(Rangefinder.class, "ac_dist")) {
				@Override
				protected void onClick() {
					super.onClick();
					hide();
					GameScene.selectCell(distance);
				}
			};
			sureBtn.setRect(rememberBox.right() + GAP, walkBox.bottom() + GAP, WIDTH / 2 - 1, 16);
			add(sureBtn);

			resize(WIDTH, (int)sureBtn.bottom() + 1);
		}
	}

	private static final CellSelector.Listener distance = new CellSelector.Listener() {
		@Override public String prompt() {
			return Messages.get(TargetWindow.class, "target");
		}
		@Override public void onSelect(Integer cell) {
			if (cell == null || !Dungeon.level.insideMap(cell)) return;
			if (cell == Dungeon.hero.pos) DistWindow.remember = false;
			float dist;
			switch (mode){
				case PYTHAGOREAN: dist = Dungeon.level.trueDistance(Dungeon.hero.pos, cell); break;
				case WALK:        dist = Dungeon.level.distance(Dungeon.hero.pos, cell); break;
				case MANHATTAN: default:
					dist = Math.abs( Dungeon.hero.pos / Dungeon.level.width() - cell / Dungeon.level.width() )
							+ Math.abs( Dungeon.hero.pos % Dungeon.level.width() - cell % Dungeon.level.width() );
					break;
			}
			GLog.h(Messages.get(Rangefinder.class, "dist", dist));
		}
	};
}