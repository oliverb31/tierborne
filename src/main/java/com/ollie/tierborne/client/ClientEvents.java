package com.ollie.tierborne.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.client.screen.SkillTreeScreen;
import com.ollie.tierborne.client.screen.PlayerMenuScreen;
import com.ollie.tierborne.client.screen.RpgUi;
import com.ollie.tierborne.playerclass.SkillBonusType;
import com.ollie.tierborne.playerclass.GeneralSkillRules;
import com.ollie.tierborne.network.ModNetwork;
import com.ollie.tierborne.network.AbilityActionPacket;
import com.ollie.tierborne.network.ToggleMovementSpeedPacket;
import com.ollie.tierborne.combat.AbilityAction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import com.ollie.tierborne.playerclass.SwordsmanPlayerClass;
import com.ollie.tierborne.playerclass.FighterPlayerClass;
import com.ollie.tierborne.playerclass.BarbarianPlayerClass;
import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.config.ClientVisualConfig;
import com.ollie.tierborne.item.ModToolMaterial;
import com.ollie.tierborne.item.ModItems;
import com.ollie.tierborne.item.TierborneArmorItem;
import com.ollie.tierborne.item.MageStaffItem;
import com.ollie.tierborne.world.inventory.MagicItemInventory;
import net.minecraft.ChatFormatting;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean utilityHeld;
    private static boolean alternateHeld;
    private static boolean alternateSecondHeld;
    private static boolean offhandUseHeld;
    private static final String MOB_FINDER_TEAM_NAME = "zz_tb_mobfinder";
    private static final Map<Integer, MobFinderGlowState> MOB_FINDER_GLOW_STATES = new HashMap<>();
    private static net.minecraft.world.scores.Scoreboard mobFinderScoreboard;
    private static net.minecraft.world.scores.PlayerTeam mobFinderTeam;
    private static Component mobFinderHoveredName;
    private static final int COOLDOWN_BAR_WIDTH=92;
    private static final int COOLDOWN_ENTRY_HEIGHT=34;
    private static final int COOLDOWN_ENTRY_GAP=5;
    private static final HumanoidModel.ArmPose DUAL_SWORD_BLOCK_POSE = HumanoidModel.ArmPose.create(
            "TIERBORNE_DUAL_SWORD_BLOCK", false, (model, entity, arm) -> {
                boolean right = arm == HumanoidArm.RIGHT;
                var modelArm = right ? model.rightArm : model.leftArm;
                modelArm.xRot = -1.08F;
                modelArm.yRot = right ? -0.22F : 0.22F;
                modelArm.zRot = right ? 0.58F : -0.58F;
            });
    private static final HumanoidModel.ArmPose UPPERCUT_POSE = HumanoidModel.ArmPose.create(
            "TIERBORNE_MONK_UPPERCUT", false, (model, entity, arm) -> {
                float progress = ClientUppercutState.progress(entity.getId(), Minecraft.getInstance().getFrameTime());
                float strike = uppercutStrike(progress);
                boolean right = arm == HumanoidArm.RIGHT;
                boolean strikingArm = arm == entity.getMainArm();
                var modelArm = right ? model.rightArm : model.leftArm;
                if (strikingArm) {
                    modelArm.xRot = Mth.lerp(strike, 0.55F, -2.35F);
                    modelArm.yRot = Mth.lerp(strike, right ? -0.32F : 0.32F, right ? 0.10F : -0.10F);
                    modelArm.zRot = Mth.lerp(strike, right ? 0.28F : -0.28F, right ? -0.18F : 0.18F);
                } else {
                    modelArm.xRot = -1.05F;
                    modelArm.yRot = right ? -0.40F : 0.40F;
                    modelArm.zRot = right ? 0.18F : -0.18F;
                }
            });
    private static final HumanoidModel.ArmPose MAGE_CAST_POSE = HumanoidModel.ArmPose.create(
            "TIERBORNE_MAGE_CAST", false, (model, entity, arm) -> {
                float progress = ClientMageCastState.progress(
                        entity.getId(), Minecraft.getInstance().getFrameTime());
                float pulse = Mth.sin(progress * (float) Math.PI);
                int style = ClientMageCastState.style(entity.getId());
                boolean right = arm == HumanoidArm.RIGHT;
                var modelArm = right ? model.rightArm : model.leftArm;
                if (style == 1) {
                    modelArm.xRot = -1.55F - pulse * 0.35F;
                    modelArm.yRot = right ? -0.55F : 0.55F;
                    modelArm.zRot = right ? 0.35F : -0.35F;
                } else if (style == 2) {
                    modelArm.xRot = -1.15F - pulse * 0.55F;
                    modelArm.yRot = right ? -0.95F : 0.95F;
                    modelArm.zRot = right ? 0.65F : -0.65F;
                } else {
                    modelArm.xRot = right ? -1.75F - pulse * 0.25F : -0.85F;
                    modelArm.yRot = right ? -0.15F : 0.55F;
                    modelArm.zRot = right ? 0.08F : -0.32F;
                }
            });

    @SubscribeEvent
    public static void onInventoryBackground(ContainerScreenEvent.Render.Background event) {
        if (!(event.getContainerScreen() instanceof InventoryScreen inventoryScreen)
                || inventoryScreen.getMenu().slots.stream()
                .noneMatch(MagicItemInventory.MagicItemSlot.class::isInstance)) return;

        int left = inventoryScreen.getGuiLeft() + MagicItemInventory.SLOT_X - 1;
        int top = inventoryScreen.getGuiTop() + MagicItemInventory.SLOT_Y - 1;
        PoseStack poseStack = event.getPoseStack();
        GuiComponent.fill(poseStack, left, top, left + 18, top + 18, 0xFF373737);
        GuiComponent.fill(poseStack, left + 1, top + 1, left + 17, top + 17, 0xFF8B8B8B);

        boolean empty = inventoryScreen.getMenu().slots.stream()
                .filter(MagicItemInventory.MagicItemSlot.class::isInstance)
                .findFirst().map(slot -> !slot.hasItem()).orElse(false);
        if (empty) {
            Minecraft.getInstance().font.drawShadow(poseStack, "M", left + 6, top + 5, 0xFF593E73);
        }
    }
    private static final KeyMapping OPEN_SKILLS = new KeyMapping(
            "key.tierborne.open_skills",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.tierborne");
    private static final KeyMapping OPEN_PLAYER_MENU = new KeyMapping(
            "key.tierborne.open_player_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            "key.categories.tierborne");
    private static final KeyMapping ALTERNATE_ATTACK = new KeyMapping("key.tierborne.alternate_attack", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.tierborne");
    private static final KeyMapping ALTERNATE_ATTACK_SECOND = new KeyMapping("key.tierborne.alternate_attack_second", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.tierborne");
    private static final KeyMapping SUBCLASS_UTILITY = new KeyMapping("key.tierborne.subclass_utility", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.tierborne");
    private static final KeyMapping TOGGLE_MOVEMENT_SPEED = new KeyMapping(
            "key.tierborne.toggle_movement_speed", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.tierborne");

    private ClientEvents() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        addEquipmentTooltip(event.getItemStack().getItem(), event.getToolTip(), Screen.hasShiftDown());
    }

    static void addEquipmentTooltip(Item item, List<Component> tooltip, boolean shiftDown) {
        int tier = progressionTier(item);
        if (tier == 0) return;
        String key = item instanceof ArmorItem ? "tooltip.tierborne.armor_tier"
                : isUpgradeTemplate(item) ? "tooltip.tierborne.template_tier"
                : "tooltip.tierborne.tool_tier";
        tooltip.add(Math.min(1, tooltip.size()),
                Component.translatable(key, tier).withStyle(ChatFormatting.GRAY));
        if (tier < 4 || !(item instanceof TierborneArmorItem || item instanceof TieredItem)) return;
        if (!shiftDown) {
            tooltip.add(Component.translatable("tooltip.tierborne.hold_shift").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (item instanceof TierborneArmorItem armor) {
            String bonus = switch (armor.armorPath()) {
                case SPEED -> "speed";
                case MAGIC -> "magic";
                case STRENGTH -> "attack";
                case DAMAGE_REDUCTION -> "defence";
                case NONE -> null;
            };
            if (bonus == null) return;
            addMaterialBonus(tooltip, Component.translatable("tooltip.tierborne.material." + bonus));
            var levelRequirement = tier >= 5 ? RpgBalanceConfig.TIER_5_ARMOR_EFFECT_LEVEL
                    : RpgBalanceConfig.TIER_4_ARMOR_EFFECT_LEVEL;
            int requiredLevel = RpgBalanceConfig.SPEC.isLoaded() ? levelRequirement.get() : levelRequirement.getDefault();
            tooltip.add(Component.translatable(
                    "tooltip.tierborne.armor_effect_level", requiredLevel)
                    .withStyle(ClientProgress.level() >= requiredLevel
                            ? ChatFormatting.GREEN : ChatFormatting.RED));
        } else if (item instanceof TieredItem tool && tool.getTier() instanceof ModToolMaterial material) {
            switch (material) {
                case SILVER, MITHRIL -> {
                    if (item instanceof SwordItem) {
                        tooltip.add(Component.translatable("tooltip.tierborne.material.mining_only")
                                .withStyle(ChatFormatting.GRAY));
                    } else {
                        addMaterialBonus(tooltip, Component.translatable("tooltip.tierborne.material.mining_speed"));
                    }
                }
                case URU, RUNIC -> addMaterialBonus(tooltip,
                        Component.translatable("tooltip.tierborne.innate_looting", material.innateLootingLevel()));
                case STEEL, ORICHALCUM -> addMaterialBonus(tooltip,
                        Component.translatable("tooltip.tierborne.material.attack"));
                case TUNGSTEN, ADAMANTITE -> addMaterialBonus(tooltip,
                        Component.translatable("tooltip.tierborne.material.durability"));
                case COPPER -> { }
            }
        }
    }

    private static void addMaterialBonus(List<Component> tooltip, Component bonus) {
        tooltip.add(Component.translatable("tooltip.tierborne.stat_bonus", bonus).withStyle(ChatFormatting.AQUA));
    }

    private static int progressionTier(Item item) {
        if (item instanceof TieredItem tieredItem) return ModToolMaterial.progressionTier(tieredItem.getTier());
        if (item instanceof MageStaffItem staff) return staff.progressionTier();
        if (item instanceof com.ollie.tierborne.item.UpgradeableWeapon weapon) return weapon.progressionTier();
        if (item instanceof TierborneArmorItem armorItem) return armorItem.progressionTier();
        if (item instanceof ArmorItem) {
            if (item == Items.LEATHER_HELMET || item == Items.LEATHER_CHESTPLATE
                    || item == Items.LEATHER_LEGGINGS || item == Items.LEATHER_BOOTS) return 1;
            if (item == Items.IRON_HELMET || item == Items.IRON_CHESTPLATE
                    || item == Items.IRON_LEGGINGS || item == Items.IRON_BOOTS) return 3;
        }
        if (item == ModItems.COPPER_UPGRADE_TEMPLATE.get()) return 2;
        if (item == ModItems.IRON_UPGRADE_TEMPLATE.get()) return 3;
        if (item == ModItems.SILVER_UPGRADE_TEMPLATE.get() || item == ModItems.URU_UPGRADE_TEMPLATE.get()
                || item == ModItems.STEEL_UPGRADE_TEMPLATE.get()
                || item == ModItems.TUNGSTEN_UPGRADE_TEMPLATE.get()) return 4;
        if (item == ModItems.MITHRIL_UPGRADE_TEMPLATE.get() || item == ModItems.RUNIC_UPGRADE_TEMPLATE.get()
                || item == ModItems.ORICHALCUM_UPGRADE_TEMPLATE.get()
                || item == ModItems.ADAMANTITE_UPGRADE_TEMPLATE.get()) return 5;
        return 0;
    }

    private static boolean isUpgradeTemplate(Item item) {
        return item == ModItems.COPPER_UPGRADE_TEMPLATE.get()
                || item == ModItems.IRON_UPGRADE_TEMPLATE.get() || item == ModItems.SILVER_UPGRADE_TEMPLATE.get() || item == ModItems.URU_UPGRADE_TEMPLATE.get()
                || item == ModItems.STEEL_UPGRADE_TEMPLATE.get() || item == ModItems.TUNGSTEN_UPGRADE_TEMPLATE.get()
                || item == ModItems.MITHRIL_UPGRADE_TEMPLATE.get() || item == ModItems.RUNIC_UPGRADE_TEMPLATE.get()
                || item == ModItems.ORICHALCUM_UPGRADE_TEMPLATE.get()
                || item == ModItems.ADAMANTITE_UPGRADE_TEMPLATE.get();
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (ClientProgress.playerClassId().isEmpty()) return;
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft minecraft = Minecraft.getInstance();
        boolean inRpgMenu = minecraft.screen instanceof PlayerMenuScreen
                || minecraft.screen instanceof SkillTreeScreen;

        if (OPEN_PLAYER_MENU.matches(event.getKey(), event.getScanCode())) {
            if (inRpgMenu) minecraft.setScreen(null);
            else if (minecraft.screen == null) minecraft.setScreen(new PlayerMenuScreen());
            return;
        }

        if (TOGGLE_MOVEMENT_SPEED.matches(event.getKey(), event.getScanCode())) {
            if (minecraft.screen == null) {
                ModNetwork.CHANNEL.sendToServer(new ToggleMovementSpeedPacket());
            }
            return;
        }

        if (!OPEN_SKILLS.matches(event.getKey(), event.getScanCode())) return;
        if (minecraft.screen instanceof SkillTreeScreen skillTree && !skillTree.isGeneralTree()) {
            minecraft.setScreen(null);
        } else if (inRpgMenu || minecraft.screen == null) {
            minecraft.setScreen(new SkillTreeScreen(false));
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ClientUppercutState.tick();
        ClientMageCastState.tick();
        ClientProgress.tryOpenSelectionScreen();
        ClientPartyState.tryOpenDungeonInvitation();
        Minecraft minecraft = Minecraft.getInstance();
        updateExplorerZoomOutlines(minecraft);
        if (minecraft.player == null) {offhandUseHeld=false;alternateHeld=false;alternateSecondHeld=false;return;}
        if(minecraft.screen!=null){if(alternateHeld){alternateHeld=false;ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(AbilityAction.ALTERNATE_RELEASE));}if(alternateSecondHeld){alternateSecondHeld=false;ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(AbilityAction.ALTERNATE_RELEASE_SECOND));}offhandUseHeld=false;return;}
        boolean alternateDown=ALTERNATE_ATTACK.isDown();
        if(alternateDown!=alternateHeld){alternateHeld=alternateDown;ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(alternateDown?AbilityAction.ALTERNATE_ATTACK:AbilityAction.ALTERNATE_RELEASE));}
        boolean alternateSecondDown=ALTERNATE_ATTACK_SECOND.isDown();
        if(alternateSecondDown!=alternateSecondHeld){alternateSecondHeld=alternateSecondDown;ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(alternateSecondDown?AbilityAction.ALTERNATE_ATTACK_SECOND:AbilityAction.ALTERNATE_RELEASE_SECOND));}
        boolean down = SUBCLASS_UTILITY.isDown();
        if (down != utilityHeld) {
            utilityHeld = down;
            ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(down ? AbilityAction.UTILITY_START : AbilityAction.UTILITY_STOP));
        }
        boolean dualWielding=ClientProgress.hasSkill(SwordsmanPlayerClass.DUAL)
                &&minecraft.player.getMainHandItem().getItem() instanceof SwordItem
                &&minecraft.player.getOffhandItem().getItem() instanceof SwordItem;
        boolean monkFists=ClientProgress.hasSkill(FighterPlayerClass.MONK)&&minecraft.player.getMainHandItem().isEmpty()&&minecraft.player.getOffhandItem().isEmpty();
        boolean useDown=minecraft.options.keyUse.isDown();
        if((dualWielding||monkFists)&&useDown&&!offhandUseHeld)ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(AbilityAction.MAIN_HAND_ATTACK));
        offhandUseHeld=useDown;
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft=Minecraft.getInstance();
        if(minecraft.player==null)return;
        boolean monkHands=ClientProgress.hasSkill(FighterPlayerClass.MONK)
                &&minecraft.player.getMainHandItem().isEmpty()&&minecraft.player.getOffhandItem().isEmpty();
        if(event.isAttack()&&(minecraft.player.getMainHandItem().getItem() instanceof SwordItem
                ||minecraft.player.getMainHandItem().getItem() instanceof AxeItem||monkHands)
                &&ClientAbilityState.blocksNormalAttack()){event.setSwingHand(false);event.setCanceled(true);return;}
        if(event.isUseItem()&&ClientProgress.hasSkill(BarbarianPlayerClass.BERSERKER)
                &&(minecraft.player.getMainHandItem().getItem() instanceof ShieldItem
                ||minecraft.player.getOffhandItem().getItem() instanceof ShieldItem)){
            event.setCanceled(true);event.setSwingHand(false);return;
        }
        boolean dualSwords=ClientProgress.hasSkill(SwordsmanPlayerClass.DUAL)&&minecraft.player.getMainHandItem().getItem() instanceof SwordItem&&minecraft.player.getOffhandItem().getItem() instanceof SwordItem;
        boolean monkFists=ClientProgress.hasSkill(FighterPlayerClass.MONK)&&minecraft.player.getMainHandItem().isEmpty()&&minecraft.player.getOffhandItem().isEmpty();
        if(!dualSwords&&!monkFists)return;
        if(event.isAttack())ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(AbilityAction.OFFHAND_ATTACK));
        else if(!event.isUseItem())return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    @SubscribeEvent
    public static void onRenderHud(RenderGuiOverlayEvent.Post event) {
        if(event.getOverlay()!=VanillaGuiOverlay.HOTBAR.type())return;
        Minecraft minecraft=Minecraft.getInstance();
        if(minecraft.player==null||minecraft.options.hideGui)return;
        renderLowHealthGlow(event, minecraft);
        renderTargetHealth(event,minecraft);
        renderPlayerHealth(event,minecraft);
        renderProgressionBar(event, minecraft);
        if(mobFinderHoveredName!=null){int centerX=event.getWindow().getGuiScaledWidth()/2;int y=event.getWindow().getGuiScaledHeight()/2+14;int textWidth=minecraft.font.width(mobFinderHoveredName);GuiComponent.fill(event.getPoseStack(),centerX-textWidth/2-3,y-2,centerX+textWidth/2+3,y+10,0xB0101319);minecraft.font.drawShadow(event.getPoseStack(),mobFinderHoveredName,centerX-textWidth/2.0F,y,0xFFE9E2D0);}
        if(ClientAbilityState.comboBonus()>0)minecraft.font.drawShadow(event.getPoseStack(),"COMBO +"+ClientAbilityState.comboBonus()+"%",8,event.getWindow().getGuiScaledHeight()-58,0xFFFFD46A);
        java.util.List<com.ollie.tierborne.combat.AbilityStatus> statuses=ClientAbilityState.statuses();
        int width=COOLDOWN_BAR_WIDTH,x=event.getWindow().getGuiScaledWidth()-width-8;
        int y=event.getWindow().getGuiScaledHeight()-58-statuses.size()*(COOLDOWN_ENTRY_HEIGHT+COOLDOWN_ENTRY_GAP);
        for(com.ollie.tierborne.combat.AbilityStatus status:statuses){
            String title=status.name()+" - "+status.stateLabel();
            minecraft.font.drawShadow(event.getPoseStack(),title,x+(width-minecraft.font.width(title))/2.0F,y,0xFFE9E2D0);
            int barY=y+13;GuiComponent.fill(event.getPoseStack(),x,barY,x+width,barY+7,0xFF71572D);GuiComponent.fill(event.getPoseStack(),x+1,barY+1,x+width-1,barY+6,0xD0101218);
            int fill=(int)Math.round((width-2)*Math.min(1.0,status.remainingTicks()/(double)Math.max(1,status.totalTicks())));
            GuiComponent.fill(event.getPoseStack(),x+1,barY+1,x+1+fill,barY+6,status.active()?0xFF4EA56B:0xFFD7AD55);
            String timer=status.stateLabel().equals("CHARGING")?Math.round(100.0*status.remainingTicks()/Math.max(1,status.totalTicks()))+"%":String.format(java.util.Locale.ROOT,"%.1fs",status.remainingTicks()/20.0);minecraft.font.drawShadow(event.getPoseStack(),timer,x+(width-minecraft.font.width(timer))/2.0F,barY+10,0xFF9B968A);y+=COOLDOWN_ENTRY_HEIGHT+COOLDOWN_ENTRY_GAP;
        }
    }

    private static void renderProgressionBar(RenderGuiOverlayEvent.Post event, Minecraft minecraft) {
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int width = 182;
        int left = (screenWidth - width) / 2;
        int top = screenHeight - 29;
        long required = ClientProgress.experienceToNextLevel();
        float progress = required <= 0 ? 1.0F
                : Mth.clamp(ClientProgress.progressionExperience() / (float) required, 0.0F, 1.0F);
        GuiComponent.fill(event.getPoseStack(), left, top, left + width, top + 5, 0xD0000000);
        GuiComponent.fill(event.getPoseStack(), left + 1, top + 1,
                left + 1 + Math.round((width - 2) * progress), top + 4, 0xFF59C7A5);
        String text = Integer.toString(ClientProgress.level());
        minecraft.font.drawShadow(event.getPoseStack(), text,
                (screenWidth - minecraft.font.width(text)) / 2.0F, top - 6, 0xFFE9E2D0);
    }

    private static void renderPlayerHealth(RenderGuiOverlayEvent.Post event, Minecraft minecraft) {
        int width = 120;
        int left = (event.getWindow().getGuiScaledWidth() - width) / 2;
        int top = event.getWindow().getGuiScaledHeight() - 59;
        float current = minecraft.player.getHealth();
        float maximum = Math.max(0.001F, minecraft.player.getMaxHealth());
        float ratio = Mth.clamp(current / maximum, 0.0F, 1.0F);
        GuiComponent.fill(event.getPoseStack(), left, top, left + width, top + 11, 0xD0000000);
        GuiComponent.fill(event.getPoseStack(), left + 1, top + 1, left + width - 1, top + 10, 0xFF35191C);
        GuiComponent.fill(event.getPoseStack(), left + 1, top + 1,
                left + 1 + Math.round((width - 2) * ratio), top + 10, 0xFF9E343C);
        String health = formatHealth(current) + "/" + formatHealth(maximum);
        GuiComponent.drawCenteredString(event.getPoseStack(), minecraft.font, Component.literal(health),
                event.getWindow().getGuiScaledWidth() / 2, top + 2, 0xFFFFFFFF);
    }

    private static void renderLowHealthGlow(RenderGuiOverlayEvent.Post event, Minecraft minecraft) {
        if (!ClientVisualConfig.LOW_HEALTH_GLOW_ENABLED.get()) return;
        float current = minecraft.player.getHealth();
        float maximum = Math.max(0.001F, minecraft.player.getMaxHealth());
        float healthRatio = current / maximum;
        if (current <= 0.0F || healthRatio > 0.20F) return;

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        float severity = Mth.clamp((0.20F - healthRatio) / 0.20F, 0.0F, 1.0F);
        int maximumWidth = 10 + Math.round(10.0F * severity);
        int maximumAlpha = 14 + Math.round(20.0F * severity);
        int bands = 4;
        int outer = 0;
        for (int index = 0; index < bands; index++) {
            int inner = Math.round(maximumWidth * (index + 1) / (float)bands);
            int alpha = Math.max(2, Math.round(maximumAlpha * (bands - index) / (float)bands));
            int color = alpha << 24 | 0x00B00000;
            GuiComponent.fill(event.getPoseStack(), outer, outer, screenWidth - outer, inner, color);
            GuiComponent.fill(event.getPoseStack(), outer, screenHeight - inner,
                    screenWidth - outer, screenHeight - outer, color);
            GuiComponent.fill(event.getPoseStack(), outer, inner, inner, screenHeight - inner, color);
            GuiComponent.fill(event.getPoseStack(), screenWidth - inner, inner,
                    screenWidth - outer, screenHeight - inner, color);
            outer = inner;
        }
    }

    @SubscribeEvent
    public static void onSettingsScreenInitialised(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof OptionsScreen screen)) return;
        Button glowButton = new Button(screen.width / 2 - 155, screen.height / 6 + 138,
                310, 20, lowHealthGlowLabel(), button -> {
                    ClientVisualConfig.LOW_HEALTH_GLOW_ENABLED.set(
                            !ClientVisualConfig.LOW_HEALTH_GLOW_ENABLED.get());
                    ClientVisualConfig.LOW_HEALTH_GLOW_ENABLED.save();
                    button.setMessage(lowHealthGlowLabel());
                });
        event.addListener(glowButton);
    }

    private static Component lowHealthGlowLabel() {
        return Component.literal("Low Health Edge Glow: "
                + (ClientVisualConfig.LOW_HEALTH_GLOW_ENABLED.get() ? "ON" : "OFF"));
    }

    private static void renderTargetHealth(RenderGuiOverlayEvent.Post event,Minecraft minecraft){
        if(minecraft.screen!=null)return;
        LivingEntity target=crosshairTarget(minecraft,8.0);
        if(target==null||!target.isAlive())return;
        int centerX=event.getWindow().getGuiScaledWidth()/2;
        int width=Math.min(190,Math.max(120,event.getWindow().getGuiScaledWidth()-32));
        int left=centerX-width/2;
        int top=40;
        int right=left+width;
        RpgUi.panel(event.getPoseStack(),left-5,top-5,right+5,top+35);
        GuiComponent.fill(event.getPoseStack(),left,top+12,right,top+22,RpgUi.GOLD_DARK);
        GuiComponent.fill(event.getPoseStack(),left+1,top+13,right-1,top+21,0xFF35191C);
        float ratio=Mth.clamp(target.getHealth()/Math.max(0.001F,target.getMaxHealth()),0.0F,1.0F);
        int fillRight=left+1+Math.round((width-2)*ratio);
        GuiComponent.fill(event.getPoseStack(),left+1,top+13,fillRight,top+21,0xFF9E343C);
        if(ratio>0.55F)GuiComponent.fill(event.getPoseStack(),left+1,top+13,fillRight,top+14,0xFFD15A57);
        GuiComponent.drawCenteredString(event.getPoseStack(),minecraft.font,target.getDisplayName(),centerX,top,RpgUi.TEXT);
        String health=formatHealth(target.getHealth())+" / "+formatHealth(target.getMaxHealth());
        GuiComponent.drawCenteredString(event.getPoseStack(),minecraft.font,Component.literal(health),centerX,top+25,RpgUi.GOLD);
    }

    private static LivingEntity crosshairTarget(Minecraft minecraft,double range){
        Entity camera=minecraft.getCameraEntity();
        if(camera==null||minecraft.level==null)return null;
        Vec3 start=camera.getEyePosition(1.0F);
        Vec3 end=start.add(camera.getViewVector(1.0F).scale(range));
        HitResult blockHit=minecraft.level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,camera));
        if(blockHit.getType()!=HitResult.Type.MISS)end=blockHit.getLocation();
        Vec3 ray=end.subtract(start);
        AABB search=camera.getBoundingBox().expandTowards(ray).inflate(1.0);
        EntityHitResult hit=ProjectileUtil.getEntityHitResult(camera,start,end,search,
                entity->entity instanceof LivingEntity living&&living.isAlive()&&!entity.isSpectator()&&entity.isPickable(),ray.lengthSqr());
        return hit!=null&&hit.getEntity() instanceof LivingEntity living?living:null;
    }

    private static String formatHealth(float value){
        float rounded=Math.round(value);
        if(Math.abs(value-rounded)<0.05F)return Integer.toString((int)rounded);
        return String.format(java.util.Locale.ROOT,"%.1f",value);
    }

    @SubscribeEvent
    public static void moveBottomHudTextAboveHealth(RenderGuiOverlayEvent.Pre event) {
        if (!isBottomHudText(event)) return;
        event.getPoseStack().pushPose();
        event.getPoseStack().translate(0.0D, -18.0D, 0.0D);
    }

    @SubscribeEvent
    public static void restoreBottomHudTextPose(RenderGuiOverlayEvent.Post event) {
        if (isBottomHudText(event)) event.getPoseStack().popPose();
    }

    private static boolean isBottomHudText(RenderGuiOverlayEvent event) {
        return event.getOverlay() == VanillaGuiOverlay.ITEM_NAME.type()
                || event.getOverlay() == VanillaGuiOverlay.RECORD_OVERLAY.type();
    }

    @SubscribeEvent
    public static void onRenderCrosshair(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()) {
            event.setCanceled(true);
            return;
        }
        if (event.getOverlay() == VanillaGuiOverlay.EXPERIENCE_BAR.type()) {
            event.setCanceled(true);
            return;
        }
        if(event.getOverlay()!=VanillaGuiOverlay.CROSSHAIR.type()
                ||(!ClientAbilityState.dualWielding()&&!ClientAbilityState.multislashActive()))return;
        Minecraft minecraft=Minecraft.getInstance();
        if(minecraft.player==null||minecraft.options.hideGui)return;
        event.setCanceled(true);
        int centerX=event.getWindow().getGuiScaledWidth()/2;
        int centerY=event.getWindow().getGuiScaledHeight()/2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0,GuiComponent.GUI_ICONS_LOCATION);
        GuiComponent.blit(event.getPoseStack(),centerX-7,centerY-7,0,0,15,15,256,256);
        if(ClientAbilityState.dualWielding()&&!ClientAbilityState.multislashActive()
                &&!ClientAbilityState.blocksNormalAttack()){
            drawChargeBar(event,centerX-18,centerY-8,ClientAbilityState.offhandCharge(),0xFF74A7E8);
            drawChargeBar(event,centerX+14,centerY-8,ClientAbilityState.mainCharge(),0xFFE8B85E);
        }
        RenderSystem.disableBlend();
    }

    private static void drawChargeBar(RenderGuiOverlayEvent event,int x,int y,float charge,int color){
        int height=16;
        GuiComponent.fill(event.getPoseStack(),x,y,x+4,y+height,0xB0000000);
        GuiComponent.fill(event.getPoseStack(),x+1,y+1,x+3,y+height-1,0xFF343434);
        int fill=Math.round((height-2)*Mth.clamp(charge,0.0F,1.0F));
        GuiComponent.fill(event.getPoseStack(),x+1,y+height-1-fill,x+3,y+height-1,color);
    }

    @SubscribeEvent
    public static void onRenderCloakedPlayer(RenderPlayerEvent.Pre event) {
        if(ClientCloakState.isCloaked(event.getEntity().getId())){event.setCanceled(true);return;}
        if(ClientBlockState.isBlocking(event.getEntity().getId())){
            event.getRenderer().getModel().rightArmPose=event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND).getItem() instanceof SwordItem&&event.getEntity().getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT||event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND).getItem() instanceof SwordItem&&event.getEntity().getMainArm()!=net.minecraft.world.entity.HumanoidArm.RIGHT?DUAL_SWORD_BLOCK_POSE:HumanoidModel.ArmPose.EMPTY;
            event.getRenderer().getModel().leftArmPose=event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND).getItem() instanceof SwordItem&&event.getEntity().getMainArm()==net.minecraft.world.entity.HumanoidArm.LEFT||event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND).getItem() instanceof SwordItem&&event.getEntity().getMainArm()!=net.minecraft.world.entity.HumanoidArm.LEFT?DUAL_SWORD_BLOCK_POSE:HumanoidModel.ArmPose.EMPTY;
        }
        if(ClientUppercutState.isActive(event.getEntity().getId())){
            event.getRenderer().getModel().rightArmPose=UPPERCUT_POSE;
            event.getRenderer().getModel().leftArmPose=UPPERCUT_POSE;
        }else if(ClientMageCastState.isActive(event.getEntity().getId())){
            event.getRenderer().getModel().rightArmPose=MAGE_CAST_POSE;
            event.getRenderer().getModel().leftArmPose=MAGE_CAST_POSE;
        }else if(event.getEntity()==Minecraft.getInstance().player&&ClientProgress.hasSkill(FighterPlayerClass.MONK)&&event.getEntity().getMainHandItem().isEmpty()&&event.getEntity().getOffhandItem().isEmpty()){event.getRenderer().getModel().rightArmPose=HumanoidModel.ArmPose.BLOCK;event.getRenderer().getModel().leftArmPose=HumanoidModel.ArmPose.BLOCK;}
    }

    @SubscribeEvent
    public static void onRenderCloakedHand(RenderHandEvent event) {
        Minecraft minecraft=Minecraft.getInstance();
        if(minecraft.player!=null&&ClientCloakState.isCloaked(minecraft.player.getId())){event.setCanceled(true);return;}
        if(minecraft.player!=null&&ClientMageCastState.isActive(minecraft.player.getId())){
            float progress=ClientMageCastState.progress(minecraft.player.getId(),event.getPartialTick());
            float pulse=Mth.sin(progress*(float)Math.PI);
            int style=ClientMageCastState.style(minecraft.player.getId());
            float side=event.getHand()==InteractionHand.MAIN_HAND?1.0F:-1.0F;
            event.getPoseStack().translate(-0.12F*side*pulse,-0.10F*pulse,-0.20F*pulse);
            event.getPoseStack().mulPose(Vector3f.XP.rotationDegrees(-(style==1?32.0F:18.0F)*pulse));
            event.getPoseStack().mulPose(Vector3f.ZP.rotationDegrees(side*(style==2?28.0F:12.0F)*pulse));
        }
        if(minecraft.player!=null&&ClientBlockState.isBlocking(minecraft.player.getId())&&event.getItemStack().getItem() instanceof SwordItem){
            boolean right=event.getHand()==InteractionHand.MAIN_HAND
                    ?minecraft.player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT
                    :minecraft.player.getMainArm()!=net.minecraft.world.entity.HumanoidArm.RIGHT;
            event.setCanceled(true);
            renderDualSwordBlockHand(event,minecraft,right);
        }
        if(minecraft.player!=null&&ClientProgress.hasSkill(FighterPlayerClass.MONK)&&minecraft.player.getMainHandItem().isEmpty()&&minecraft.player.getOffhandItem().isEmpty()&&event.getItemStack().isEmpty()){
            event.setCanceled(true);
            if(event.getHand()==InteractionHand.MAIN_HAND){
                HumanoidArm mainArm=minecraft.player.getMainArm();
                HumanoidArm offArm=mainArm.getOpposite();
                if(ClientUppercutState.isActive(minecraft.player.getId())){
                    float progress=ClientUppercutState.progress(minecraft.player.getId(),event.getPartialTick());
                    renderMonkUppercutArm(event,minecraft,mainArm,progress,true);
                    renderMonkUppercutArm(event,minecraft,offArm,progress,false);
                }else{
                    InteractionHand swinging=minecraft.player.swingingArm;
                    float attack=minecraft.player.getAttackAnim(event.getPartialTick());
                    renderMonkArm(event,minecraft,mainArm,swinging==InteractionHand.MAIN_HAND?attack:0.0F);
                    renderMonkArm(event,minecraft,offArm,swinging==InteractionHand.OFF_HAND?attack:0.0F);
                }
            }
        }
    }

    private static void renderMonkUppercutArm(RenderHandEvent event,Minecraft minecraft,
                                               HumanoidArm arm,float progress,boolean strikingArm){
        boolean right=arm==HumanoidArm.RIGHT;
        float side=right?1.0F:-1.0F;
        float strike=uppercutStrike(progress);
        event.getPoseStack().pushPose();
        if(strikingArm){
            event.getPoseStack().translate(-0.14F*side+0.18F*side*strike,
                    0.34F-0.58F*strike,0.02F-0.44F*strike);
            event.getPoseStack().mulPose(Vector3f.XP.rotationDegrees(Mth.lerp(strike,24.0F,-72.0F)));
            event.getPoseStack().mulPose(Vector3f.YP.rotationDegrees(Mth.lerp(strike,-12.0F*side,8.0F*side)));
            event.getPoseStack().mulPose(Vector3f.ZP.rotationDegrees(Mth.lerp(strike,18.0F*side,-14.0F*side)));
        }else{
            event.getPoseStack().translate(0.13F*side,0.13F,-0.13F);
            event.getPoseStack().mulPose(Vector3f.XP.rotationDegrees(-15.0F));
            event.getPoseStack().mulPose(Vector3f.YP.rotationDegrees(10.0F*side));
            event.getPoseStack().mulPose(Vector3f.ZP.rotationDegrees(16.0F*side));
        }
        minecraft.gameRenderer.itemInHandRenderer.renderPlayerArm(event.getPoseStack(),
                event.getMultiBufferSource(),event.getPackedLight(),0.0F,0.0F,arm);
        event.getPoseStack().popPose();
    }

    private static float uppercutStrike(float progress){
        float windup=Mth.clamp(progress/0.28F,0.0F,1.0F);
        float rise=Mth.clamp((progress-0.22F)/0.38F,0.0F,1.0F);
        float recovery=Mth.clamp((progress-0.72F)/0.28F,0.0F,1.0F);
        float easedRise=rise*rise*(3.0F-2.0F*rise);
        float easedRecovery=recovery*recovery*(3.0F-2.0F*recovery);
        return Mth.clamp(easedRise*(1.0F-easedRecovery)+windup*0.04F,0.0F,1.0F);
    }

    private static void renderDualSwordBlockHand(RenderHandEvent event, Minecraft minecraft, boolean right) {
        float side = right ? 1.0F : -1.0F;
        HumanoidArm arm = right ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        event.getPoseStack().pushPose();
        event.getPoseStack().translate(-0.35F * side, -0.10F, -0.50F);
        event.getPoseStack().mulPose(Vector3f.YP.rotationDegrees(-35.0F * side));
        event.getPoseStack().mulPose(Vector3f.ZP.rotationDegrees(42.0F * side));

        event.getPoseStack().pushPose();
        event.getPoseStack().scale(0.52F, 0.90F, 0.52F);
        minecraft.gameRenderer.itemInHandRenderer.renderPlayerArm(event.getPoseStack(),
                event.getMultiBufferSource(), event.getPackedLight(), 0.0F, 0.0F, arm);
        event.getPoseStack().popPose();

        event.getPoseStack().pushPose();
        event.getPoseStack().translate(0.291F * side, -0.271F, -0.374F);
        minecraft.gameRenderer.itemInHandRenderer.renderItem(minecraft.player, event.getItemStack(),
                right ? net.minecraft.client.renderer.block.model.ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND
                        : net.minecraft.client.renderer.block.model.ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                !right, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
        event.getPoseStack().popPose();
        event.getPoseStack().popPose();
    }

    private static void renderMonkArm(RenderHandEvent event, Minecraft minecraft, HumanoidArm arm, float swing) {
        boolean right = arm == HumanoidArm.RIGHT;
        float age = minecraft.player.tickCount + event.getPartialTick();
        float breathing = Mth.sin(age * 0.09F);
        float movement = Mth.clamp((float) minecraft.player.getDeltaMovement().horizontalDistance() * 8.0F,
                0.0F, 1.0F);
        float stride = Mth.sin(age * 0.65F);
        float step = Mth.abs(Mth.cos(age * 0.65F));
        float punch = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);

        double lateralBob = stride * movement * 0.012F * (right ? 1.0F : -1.0F);
        double verticalBob = step * movement * 0.025F + breathing * 0.012F;
        double depthBob = breathing * 0.008F - punch * 0.18F;

        event.getPoseStack().pushPose();
        event.getPoseStack().translate((right ? -0.12 : 0.12) + lateralBob,
                0.19 + verticalBob - punch * 0.035F,
                -0.08 + depthBob);
        event.getPoseStack().mulPose(Vector3f.XP.rotationDegrees(-8.0F + punch * 16.0F));
        event.getPoseStack().mulPose(Vector3f.YP.rotationDegrees((right ? 8.0F : -8.0F)
                + stride * movement * (right ? 2.0F : -2.0F)));
        event.getPoseStack().mulPose(Vector3f.ZP.rotationDegrees((right ? 12.0F : -12.0F)
                + breathing * (right ? 1.2F : -1.2F)));
        minecraft.gameRenderer.itemInHandRenderer.renderPlayerArm(event.getPoseStack(),
                event.getMultiBufferSource(), event.getPackedLight(), 0.0F, swing, arm);
        event.getPoseStack().popPose();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearExplorerZoomOutlines(Minecraft.getInstance());
        ClientProgress.clear();
        ClientCloakState.clear();
        ClientBlockState.clear();
        ClientUppercutState.clear();
        ClientMageCastState.clear();
        ClientAbilityState.clear();
        ClientPartyState.clear();
        offhandUseHeld=false;
        alternateHeld=false;
        alternateSecondHeld=false;
    }

    private static void updateExplorerZoomOutlines(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.level == null || !isMobFinderActive()) {
            clearExplorerZoomOutlines(minecraft);
            return;
        }

        net.minecraft.world.scores.Scoreboard scoreboard = minecraft.level.getScoreboard();
        if (mobFinderScoreboard != scoreboard) {
            MOB_FINDER_GLOW_STATES.clear();
            mobFinderScoreboard = scoreboard;
            mobFinderTeam = scoreboard.getPlayerTeam(MOB_FINDER_TEAM_NAME);
            if (mobFinderTeam == null) {
                mobFinderTeam = scoreboard.addPlayerTeam(MOB_FINDER_TEAM_NAME);
            }
            mobFinderTeam.setColor(ChatFormatting.AQUA);
        }

        double range = RpgBalanceConfig.EXPLORER_ZOOM_OUTLINE_RANGE.get();
        double rangeSquared = range * range;
        Set<Integer> mobsInRange = new HashSet<>();
        Vec3 eyePosition=minecraft.player.getEyePosition(1.0F);
        Vec3 look=minecraft.player.getViewVector(1.0F).normalize();
        double bestAim=0.995D;
        Component hoveredName=null;
        for (Mob mob : minecraft.level.getEntitiesOfClass(Mob.class,
                minecraft.player.getBoundingBox().inflate(range),
                mob -> mob.isAlive() && mob.distanceToSqr(minecraft.player) <= rangeSquared)) {
            mobsInRange.add(mob.getId());
            MobFinderGlowState glowState = MOB_FINDER_GLOW_STATES.computeIfAbsent(mob.getId(), ignored ->
                    new MobFinderGlowState(mob.isCurrentlyGlowing(), scoreboard.getPlayersTeam(mob.getScoreboardName()),
                            mob.getScoreboardName()));

            // Normal entity-data synchronization can clear a client-only glowing flag. Reapply it each tick
            // so Mob Finder's outline stays visible through walls for the full active duration.
            mob.setGlowingTag(true);
            if (scoreboard.getPlayersTeam(glowState.scoreboardName()) != mobFinderTeam) {
                scoreboard.addPlayerToTeam(glowState.scoreboardName(), mobFinderTeam);
            }
            Vec3 toward=mob.getBoundingBox().getCenter().subtract(eyePosition);
            if(toward.lengthSqr()>0.0001D){double aim=look.dot(toward.normalize());if(aim>bestAim){bestAim=aim;hoveredName=mob.getDisplayName();}}
        }
        mobFinderHoveredName=hoveredName;

        Iterator<Map.Entry<Integer, MobFinderGlowState>> outlined = MOB_FINDER_GLOW_STATES.entrySet().iterator();
        while (outlined.hasNext()) {
            Map.Entry<Integer, MobFinderGlowState> entry = outlined.next();
            int entityId = entry.getKey();
            if (mobsInRange.contains(entityId)) continue;
            Entity entity = minecraft.level.getEntity(entityId);
            restoreMobFinderGlow(scoreboard, entity, entry.getValue());
            outlined.remove();
        }
    }

    private static void clearExplorerZoomOutlines(Minecraft minecraft) {
        if (minecraft.level != null && mobFinderScoreboard == minecraft.level.getScoreboard()) {
            for (Map.Entry<Integer, MobFinderGlowState> entry : MOB_FINDER_GLOW_STATES.entrySet()) {
                restoreMobFinderGlow(mobFinderScoreboard, minecraft.level.getEntity(entry.getKey()), entry.getValue());
            }
        }
        MOB_FINDER_GLOW_STATES.clear();
        mobFinderScoreboard = null;
        mobFinderTeam = null;
        mobFinderHoveredName=null;
    }

    private static void restoreMobFinderGlow(net.minecraft.world.scores.Scoreboard scoreboard, Entity entity,
                                              MobFinderGlowState glowState) {
        if (entity != null) {
            entity.setGlowingTag(glowState.originallyGlowing());
        }
        if (mobFinderTeam != null && scoreboard.getPlayersTeam(glowState.scoreboardName()) == mobFinderTeam) {
            scoreboard.removePlayerFromTeam(glowState.scoreboardName(), mobFinderTeam);
            net.minecraft.world.scores.PlayerTeam originalTeam = glowState.originalTeam();
            if (originalTeam != null && scoreboard.getPlayerTeam(originalTeam.getName()) == originalTeam) {
                scoreboard.addPlayerToTeam(glowState.scoreboardName(), originalTeam);
            }
        }
    }

    private record MobFinderGlowState(boolean originallyGlowing,
                                      net.minecraft.world.scores.PlayerTeam originalTeam,
                                      String scoreboardName) {
    }

    private static boolean isMobFinderActive() {
        return ClientAbilityState.statuses().stream()
                .anyMatch(status -> status.name().equals("Mob Finder") && status.active());
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!event.getEntity().level.isClientSide()) return;
        int bonus = 0;
        if (GeneralSkillRules.isWoodBlock(event.getState())) {
            bonus = ClientProgress.totalBonus(SkillBonusType.WOODCUTTING_SPEED);
        } else if (event.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            bonus = ClientProgress.totalBonus(SkillBonusType.MINING_SPEED);
        }
        if (bonus > 0) event.setNewSpeed(event.getNewSpeed() * (1.0F + bonus / 100.0F));
    }

    /** Removes only Tierborne's intrinsic speed contribution from the vanilla FOV calculation. */
    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        float result = event.getFovModifier();
        if (!ClientProgress.moddedMovementSpeedEnabled()) {
            return;
        }
        double bonus = ClientProgress.totalBonus(SkillBonusType.MOVEMENT_SPEED);
        if(ClientProgress.hasSkill(SwordsmanPlayerClass.SWORDMASTER))bonus+=RpgBalanceConfig.SWORDMASTER_SPEED.get();
        if(ClientProgress.hasSkill(SwordsmanPlayerClass.SM_SPEED))bonus+=RpgBalanceConfig.SWORDMASTER_UPGRADE_SPEED.get();
        if(ClientProgress.hasSkill(SwordsmanPlayerClass.ROGUE))bonus+=RpgBalanceConfig.ROGUE_SPEED.get();
        if(ClientProgress.hasSkill(FighterPlayerClass.MONK_MOVE))bonus+=RpgBalanceConfig.FIGHTER_MONK_PATH_MOVE.get();
        if(ClientProgress.hasSkill(FighterPlayerClass.MONK))bonus+=RpgBalanceConfig.MONK_MOVE.get();
        double voluntaryLimit = ClientProgress.movementSpeedLimitPercent() / 100.0;
        if (bonus == 0 && voluntaryLimit == 1.0) {
            return;
        }
        float walkingSpeed = event.getPlayer().getAbilities().getWalkingSpeed();
        if (walkingSpeed == 0.0F) return;

        double speedWithBonus = event.getPlayer().getAttributeValue(Attributes.MOVEMENT_SPEED);
        double speedWithoutBonus = speedWithBonus / ((1.0 + bonus / 100.0) * voluntaryLimit);
        double currentSpeedFactor = (speedWithBonus / walkingSpeed + 1.0) / 2.0;
        double compensatedSpeedFactor = (speedWithoutBonus / walkingSpeed + 1.0) / 2.0;
        if (currentSpeedFactor == 0.0) return;

        float compensatedRawFov = (float) (event.getFovModifier()
                / currentSpeedFactor * compensatedSpeedFactor);
        double effectScale = Minecraft.getInstance().options.fovEffectScale().get();
        result = (float) Mth.lerp(effectScale, 1.0F, compensatedRawFov);
        event.setNewFovModifier(result);
    }

    @Mod.EventBusSubscriber(modid = Tierborne.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {}

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN_SKILLS);
            event.register(OPEN_PLAYER_MENU);
            event.register(ALTERNATE_ATTACK);
            event.register(ALTERNATE_ATTACK_SECOND);
            event.register(SUBCLASS_UTILITY);
            event.register(TOGGLE_MOVEMENT_SPEED);
        }
    }
}
