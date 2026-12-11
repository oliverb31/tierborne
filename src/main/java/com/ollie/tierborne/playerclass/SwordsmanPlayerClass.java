package com.ollie.tierborne.playerclass;

import com.ollie.tierborne.Tierborne;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import java.util.List;
import java.util.Set;

public final class SwordsmanPlayerClass extends PlayerClass {
    public static final String ID="swordsman", ROOT="swordsman_root", SWORD_DAMAGE_1="sword_damage", SWORD_DAMAGE_2="sword_damage_2", MOVE_SPEED_1="move_speed", MOVE_SPEED_2="move_speed_2";
    public static final String HEAVY_PATH="heavy_swordsman_path", MAGIC_PATH="magic_swordsman_path", ROGUE_PATH_1="rogue_path_speed_1", ROGUE_PATH_2="rogue_path_speed_2";
    public static final String DASH_STRIKE="swordsman_dash_strike", MULTISLASH="swordsman_multislash", HEAVY_ATTACK="swordsman_heavy_attack", CLOAK="swordsman_cloak", FIREBALL="swordsman_fireball";
    public static final String SWORDMASTER="swordsman_subclass_swordmaster", DUAL="swordsman_subclass_dual", HEAVY="swordsman_subclass_heavy", ROGUE="swordsman_subclass_rogue", MAGIC="swordsman_subclass_magic";
    public static final String SM_DAMAGE="swordmaster_damage", SM_SPEED="swordmaster_speed", SM_DASH_STRIKE="swordmaster_dash_strike_upgrade", SM_DASH="swordmaster_dash_upgrade";
    public static final String DASH_DISTANCE="swordsman_dash_distance", DASH_COOLDOWN="swordsman_dash_cooldown";
    public static final String DUAL_SPEED="dual_attack_speed", DUAL_DAMAGE="dual_damage", PARRY="dual_parry", IMPROVED_BLOCK="dual_improved_block";
    public static final String HEAVY_DAMAGE="heavy_damage", HEAVY_RANGE="heavy_range", HEAVY_RECOVERY="heavy_attack_recovery", HEAVY_ATTACK_DAMAGE="heavy_attack_damage", HEAVY_ATTACK_COOLDOWN="heavy_attack_cooldown", LEAP_STRIKE="heavy_leap_strike";
    public static final String BACKSTAB="rogue_backstab", BACKSTAB_II="rogue_backstab_2", BACKSTAB_III="rogue_backstab_3", FIRST_HIT="rogue_first_hit", NON_AGGRO="rogue_non_aggro";
    public static final String ROGUE_SWORD_DAMAGE_I="rogue_sword_damage_1", ROGUE_SWORD_DAMAGE_II="rogue_sword_damage_2", ROGUE_SWORD_SPEED_I="rogue_sword_speed_1", ROGUE_SWORD_SPEED_II="rogue_sword_speed_2";
    public static final String CLOAK_RECOVERY_I="rogue_cloak_recovery_1", CLOAK_RECOVERY_II="rogue_cloak_recovery_2", CLOAK_EXECUTION="rogue_cloak_execution";
    public static final String ELEMENTAL_VULNERABILITY="magic_elemental_vulnerability", FIREBALL_COOLDOWN="magic_fireball_cooldown", FIREBALL_CHARGE="magic_fireball_charge", TRIPLE_FIREBALL="magic_homing_fireball";
    public static final String FIREBALL_SPEED_I="magic_fireball_speed_1", FIREBALL_SPEED_II="magic_fireball_speed_2", FIREBALL_DAMAGE_I="magic_fireball_damage_1", FIREBALL_DAMAGE_II="magic_fireball_damage_2", FLAME_SLASH="magic_additional_fireball";
    private static final List<String> SUBCLASSES=List.of(SWORDMASTER,DUAL,HEAVY,ROGUE,MAGIC);
    private static final List<Skill> SKILLS=List.of(
        skill(ROOT,"Swordsman","Gain 50% sword damage as the foundation of the Swordsman path.",0,Items.DIAMOND_SWORD,0,5,List.of(),List.of(),true,new SkillUpgrade(SkillBonusType.SWORD_DAMAGE,50),SkillEffect.NONE),
        skill(SWORD_DAMAGE_2,"Sword Damage","Adds another 30% sword damage.",1,Items.DIAMOND_SWORD,0,4,List.of(ROOT),List.of(),false,new SkillUpgrade(SkillBonusType.SWORD_DAMAGE,30),SkillEffect.NONE),
        speed(MOVE_SPEED_1,"Movement Speed I",30,0,6,ROOT), speed(MOVE_SPEED_2,"Movement Speed II",50,0,7,MOVE_SPEED_1),
        skill(HEAVY_PATH,"Heavy Blade Training","Adds 30% sword damage on the independent Heavy Swordsman path.",1,Items.NETHERITE_SWORD,2,5,List.of(ROOT),List.of(),false,new SkillUpgrade(SkillBonusType.SWORD_DAMAGE,30),SkillEffect.NONE),
        skill(MAGIC_PATH,"Spellblade Training","Adds 30% sword damage on the independent Magic Swordsman path.",1,Items.GOLDEN_SWORD,3,3,List.of(ROOT),List.of(),false,new SkillUpgrade(SkillBonusType.SWORD_DAMAGE,30),SkillEffect.NONE),
        speed(ROGUE_PATH_1,"Rogue Movement I",30,-1,5,ROOT), speed(ROGUE_PATH_2,"Rogue Movement II",50,-2,5,ROGUE_PATH_1),
        upgrade("swordsman_minor_damage_1","Blade Practice I",SkillBonusType.SWORD_DAMAGE,5,Items.IRON_SWORD,8,0,ROOT),
        upgrade("swordsman_minor_damage_2","Blade Practice II",SkillBonusType.SWORD_DAMAGE,5,Items.IRON_SWORD,9,0,"swordsman_minor_damage_1"),
        upgrade("swordsman_minor_movement","Footwork",SkillBonusType.MOVEMENT_SPEED,5,Items.LEATHER_BOOTS,8,1,ROOT),
        upgrade("swordsman_minor_recovery","Blade Rhythm",SkillBonusType.MELEE_CHARGE_SPEED,5,Items.SUGAR,9,1,"swordsman_minor_movement"),
        alt(DASH_STRIKE,"Dash Strike","Dash forward and strike using its configured damage modifier.",Items.GOLDEN_SWORD,2,2,SWORD_DAMAGE_2),
        alt(MULTISLASH,"Multislash","Deal one combined hit equal to two full-power strikes from each equipped sword.",Items.IRON_SWORD,-2,8,MOVE_SPEED_2),
        alt(HEAVY_ATTACK,"Heavy Attack","Deal double full-charge damage without locking your normal attacks.",Items.NETHERITE_SWORD,2,6,HEAVY_PATH),
        alt(CLOAK,"Cloak","Become invisible and shed hostile attention for the configured duration.",Items.ENDER_EYE,-3,5,ROGUE_PATH_2),
        alt(FIREBALL,"Fireball","Cast a fire projectile.",Items.FIRE_CHARGE,4,3,MAGIC_PATH),
        subclass(SWORDMASTER,"Swordmaster",Items.DIAMOND_SWORD,4,1,DASH_STRIKE), subclass(DUAL,"Dual Swordsman",Items.IRON_SWORD,-4,9,MULTISLASH),
        subclass(HEAVY,"Heavy Swordsman",Items.NETHERITE_SWORD,4,7,HEAVY_ATTACK),
        skill(ROGUE,"Rogue","Choose the Rogue class subclass. Gain 50% backstab damage and exclude the other class subclasses.",2,Items.LEATHER_BOOTS,-5,5,List.of(CLOAK),SUBCLASSES.stream().filter(s->!s.equals(ROGUE)).toList(),false,null,SkillEffect.CLASS_SUBCLASS),
        subclass(MAGIC,"Magic Swordsman",Items.GOLDEN_SWORD,6,3,FIREBALL),
        node(DASH_DISTANCE,"Dash Distance","Increases Dash Strike travel distance.",Items.FEATHER,5,0,SWORDMASTER),
        node(DASH_COOLDOWN,"Dash Recovery","Reduces Dash Strike cooldown.",Items.CLOCK,6,0,DASH_DISTANCE),
        node(SM_DAMAGE,"Increased Sword Damage","Further increases Swordmaster sword damage.",Items.DIAMOND_SWORD,4,-1,SWORDMASTER), node(SM_SPEED,"Increased Movement Speed","Further increases intrinsic speed.",Items.SUGAR,5,1,SWORDMASTER),
        node(SM_DASH_STRIKE,"Dash Strike Upgrade","Increases Dash Strike damage.",Items.GOLDEN_SWORD,4,-2,SM_DAMAGE), node(SM_DASH,"Dash Upgrade","Improves Swordmaster's normal Dash velocity and cooldown.",Items.FEATHER,6,1,SM_SPEED),
        node(DUAL_SPEED,"Increased Attack Speed","Both independent sword timers recharge faster.",Items.SUGAR,-5,10,DUAL), node(DUAL_DAMAGE,"Increased Damage Per Sword","Reduces the per-sword damage penalty.",Items.DIAMOND_SWORD,-4,10,DUAL),
        node(PARRY,"Parry","Blocking can counterattack with both swords.",Items.SHIELD,-6,11,DUAL_SPEED), node(IMPROVED_BLOCK,"Steadfast Guard","Prevents knockback while sword Block is active.",Items.SHIELD,-4,11,DUAL_DAMAGE),
        node(HEAVY_DAMAGE,"Further Increased Sword Damage","Further increases Heavy Swordsman damage.",Items.NETHERITE_SWORD,4,8,HEAVY), node(HEAVY_RANGE,"Increased Range","Increases Heavy Swordsman melee reach.",Items.STICK,5,8,HEAVY),
        node(HEAVY_ATTACK_DAMAGE,"Increased Heavy Attack Damage","Raises Heavy Attack damage beyond double damage.",Items.NETHERITE_SWORD,4,9,HEAVY_DAMAGE),
        node(HEAVY_ATTACK_COOLDOWN,"Reduced Heavy Attack Cooldown","Reduces Heavy Attack cooldown.",Items.CLOCK,6,9,HEAVY), alt(LEAP_STRIKE,"Leap Strike","Leap and strike nearby enemies when landing.",Items.IRON_BOOTS,5,10,HEAVY_RANGE),
        node(BACKSTAB,"Backstab Damage I","Adds 20% damage when attacking from behind.",Items.IRON_SWORD,-5,3,ROGUE),
        node(BACKSTAB_II,"Backstab Damage II","Adds another 20% damage when attacking from behind.",Items.IRON_SWORD,-6,3,BACKSTAB),
        node(BACKSTAB_III,"Backstab Damage III","Adds another 30% damage when attacking from behind.",Items.DIAMOND_SWORD,-7,3,BACKSTAB_II),
        upgrade(ROGUE_SWORD_DAMAGE_I,"Rogue Sword Damage I",SkillBonusType.SWORD_DAMAGE,5,Items.IRON_SWORD,-5,4,ROGUE),
        upgrade(ROGUE_SWORD_DAMAGE_II,"Rogue Sword Damage II",SkillBonusType.SWORD_DAMAGE,5,Items.IRON_SWORD,-6,4,ROGUE_SWORD_DAMAGE_I),
        upgrade(ROGUE_SWORD_SPEED_I,"Rogue Sword Speed I",SkillBonusType.MELEE_CHARGE_SPEED,10,Items.SUGAR,-5,5,ROGUE),
        upgrade(ROGUE_SWORD_SPEED_II,"Rogue Sword Speed II",SkillBonusType.MELEE_CHARGE_SPEED,10,Items.SUGAR,-6,5,ROGUE_SWORD_SPEED_I),
        node(CLOAK_RECOVERY_I,"Cloak Recovery I","Reduces Cloak cooldown by 0.5 seconds.",Items.CLOCK,-5,6,ROGUE),
        node(CLOAK_RECOVERY_II,"Cloak Recovery II","Reduces Cloak cooldown by another 0.5 seconds.",Items.CLOCK,-6,6,CLOAK_RECOVERY_I),
        node(CLOAK_EXECUTION,"Unseen Execution","A fatal attack made from Cloak refreshes Cloak instead of breaking it.",Items.ENDER_EYE,-7,6,CLOAK_RECOVERY_II),
        node(FIRST_HIT,"First Hit Damage","Increases the first hit after disengaging.",Items.CLOCK,-5,7,ROGUE), node(NON_AGGRO,"Non-Aggro Damage","Increases damage against mobs not targeting you.",Items.ENDER_EYE,-6,7,FIRST_HIT),
        node(ELEMENTAL_VULNERABILITY,"Elemental Vulnerability","Sword hits expose enemies to increased elemental damage.",Items.BLAZE_POWDER,6,2,MAGIC),
        node(FIREBALL_COOLDOWN,"Lower Fireball Cooldown","Reduces Fireball's cooldown.",Items.CLOCK,6,3,MAGIC),
        node(FIREBALL_CHARGE,"Fireball Charge","Hold and release Fireball to scale its damage.",Items.FIRE_CHARGE,7,4,MAGIC),
        node(FIREBALL_SPEED_I,"Fireball Speed I","Increases all Fireball projectile movement speed.",Items.SUGAR,7,2,MAGIC),
        node(FIREBALL_SPEED_II,"Fireball Speed II","Further increases all Fireball projectile movement speed.",Items.FEATHER,8,2,FIREBALL_SPEED_I),
        node(FIREBALL_DAMAGE_I,"Fireball Damage I","Increases all Fireball projectile damage.",Items.BLAZE_POWDER,6,6,MAGIC),
        node(FIREBALL_DAMAGE_II,"Fireball Damage II","Further increases all Fireball projectile damage.",Items.FIRE_CHARGE,7,7,FIREBALL_DAMAGE_I),
        node(TRIPLE_FIREBALL,"Triple Fireball","Launch up to three Fireballs through rapid recasts that inherit the first shot's charge.",Items.FIRE_CHARGE,9,4,List.of(FIREBALL_SPEED_II,FIREBALL_CHARGE,FIREBALL_DAMAGE_II)),
        alt(FLAME_SLASH,"Flame Slash","Launch a broad travelling crescent dealing twice full-charge Fireball damage.",Items.BLAZE_POWDER,10,4,TRIPLE_FIREBALL)
    );
    public SwordsmanPlayerClass(){super(ID,"Swordsman","A relentless blade master built for fast, close combat.",texture("swordsman"),Items.IRON_SWORD,List.of("Swordmaster","Dual Swordsman","Heavy Swordsman","Rogue","Magic Swordsman"));}
    @Override public List<Skill> skills(){return SKILLS;}
    public Skill selectedSubclass(Set<String> skills){return SKILLS.stream().filter(s->s.effect()==SkillEffect.CLASS_SUBCLASS&&skills.contains(s.id())).findFirst().orElse(null);}
    private static Skill subclass(String id,String name,Item icon,int x,int y,String pre){return skill(id,name,"Choose the "+name+" class subclass. Excludes the other class subclasses.",2,icon,x,y,List.of(pre),SUBCLASSES.stream().filter(s->!s.equals(id)).toList(),false,null,SkillEffect.CLASS_SUBCLASS);}
    private static Skill alt(String id,String name,String desc,Item icon,int x,int y,String pre){return skill(id,name,"Alternate Attack: "+desc,1,icon,x,y,List.of(pre),List.of(),false,null,SkillEffect.ALTERNATE_ATTACK);}
    private static Skill node(String id,String name,String desc,Item icon,int x,int y,String pre){return skill(id,name,desc,1,icon,x,y,List.of(pre),List.of(),false,null,SkillEffect.NONE);}
    private static Skill node(String id,String name,String desc,Item icon,int x,int y,List<String> prerequisites){return skill(id,name,desc,1,icon,x,y,prerequisites,List.of(),false,null,SkillEffect.NONE);}
    private static Skill speed(String id,String name,int amount,int x,int y,String pre){return new Skill(id,name,"+"+amount+"%","Adds "+amount+"% intrinsic movement speed.",1,texture(id),SkillIcon.effect(MobEffects.MOVEMENT_SPEED),x,y,List.of(pre),List.of(),false,new SkillUpgrade(SkillBonusType.MOVEMENT_SPEED,amount),SkillEffect.NONE);}
    private static Skill upgrade(String id,String name,SkillBonusType type,int amount,Item icon,int x,int y,String pre){return skill(id,name,"Adds "+amount+"% "+type.displayName()+".",1,icon,x,y,List.of(pre),List.of(),false,new SkillUpgrade(type,amount),SkillEffect.NONE);}
    private static Skill skill(String id,String name,String desc,int cost,Item item,int x,int y,List<String> pre,List<String> exclusions,boolean automatic,SkillUpgrade upgrade,SkillEffect effect){return new Skill(id,name,name.substring(0,1),desc,cost,texture(id),SkillIcon.item(item),x,y,pre,exclusions,automatic,upgrade,effect);}
    private static ResourceLocation texture(String name){return new ResourceLocation(Tierborne.MOD_ID,"textures/gui/icons/"+name+".png");}
}
