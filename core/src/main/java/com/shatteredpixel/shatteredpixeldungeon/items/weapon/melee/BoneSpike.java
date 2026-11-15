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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.UnRealTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BoneSpike extends MeleeWeapon {

    private static final String AC_PRICK = "prick";
    private static final String AC_ID    = "IDENTIFY";

    public static final Class<? extends FlavourBuff>[] usableDebuffs
        = new Class[]{Cripple.class, Weakness.class, Vulnerable.class, Blindness.class, Vertigo.class, Hex.class};

    {
        image = ItemSpriteSheet.BONE_SPIKE;
        hitSound = Assets.Sounds.HIT_STAB;
        hitSoundPitch = 1.1f;

        tier = 1;

        unique = true;
        bones = false;
        defaultAction = AC_PRICK;
    }

    @Override
    public int max(int lvl){
        return Math.round(3.5f * (tier+1)) +
                lvl*tier;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions( hero );
        if (hero.buff(PrickCooldown.class) == null) actions.add(AC_PRICK);
        if (hero.hasTalent(Talent.BLOOD_INTUITION) && hero.buff(Invulnerability.class) == null) actions.add( AC_ID );
        return actions;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (Math.min(damage, defender.HP) >= 4 && attacker.HP < attacker.HT){
            attacker.HP ++;
            attacker.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.33f, 2 );
        }
        return super.proc( attacker, defender, damage );
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_PRICK) && hero.buff(PrickCooldown.class) == null){
            ArrayList<Class<? extends FlavourBuff>> validDebuffs = new ArrayList<>();

            for (Class<? extends FlavourBuff> cls : usableDebuffs) if (hero.buff(cls) == null) validDebuffs.add(cls);
            Buff.affect(hero, Random.element(validDebuffs), 1f);
            Dungeon.observe();

            if (hero.hasTalent(Talent.BLURING_BODY) && hero.buff(SafePrickCooldown.class) == null){
                Buff.affect(hero, Invisibility.class, 2f);
                Buff.affect(hero, SafePrickCooldown.class, 99 - 20 * hero.pointsInTalent(Talent.BLURING_BODY));
            }

            if (hero.hasTalent(Talent.SAFE_PRICK)) {
                int shield = 1 + hero.pointsInTalent(Talent.SAFE_PRICK);
                Buff.affect(hero, Barrier.class).setShield(shield);
                hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
            }

            Buff.affect(hero, PrickCooldown.class, 19);

            hero.sprite.operate( hero.pos );
            Sample.INSTANCE.play(Assets.Sounds.CURSED);
            hero.sprite.emitter().burst( ShadowParticle.CURSE, 3 );

        } else if (action.equals(AC_ID) && hero.hasTalent(Talent.BLOOD_INTUITION)){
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
                    return (item instanceof EquipableItem || item instanceof Wand) && !item.isIdentified();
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
        }
    }

    public static class SafePrickCooldown extends FlavourBuff {
        public int icon() { return BuffIndicator.TIME; }
        public void tintIcon(Image icon) { icon.hardlight(0.4f, 0.0f, 0.9f); }
    }

    public static class PrickCooldown extends FlavourBuff {
        public int icon() { return BuffIndicator.TIME; }
        public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.0f, 0.6f); }
    }
}