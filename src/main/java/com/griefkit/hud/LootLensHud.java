/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.hud.HudElement
 *  meteordevelopment.meteorclient.systems.hud.HudElementInfo
 *  meteordevelopment.meteorclient.systems.hud.HudRenderer
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 */
package com.griefkit.hud;

import com.hunterbuddy.HunterBuddyAddon;
import com.griefkit.hud.HudAppearance;
import com.griefkit.modules.LootLens;
import java.util.ArrayList;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class LootLensHud
extends HudElement {
    public static final HudElementInfo<LootLensHud> INFO = new HudElementInfo(HunterBuddyAddon.HUD_GROUP, "loot-lens", "Shows nearby double chests, shulker boxes, and ender chests from Loot Lens.", LootLensHud::new);
    private final SettingGroup sgGeneral;
    private final Setting<Double> textScale;
    private final Setting<Double> paddingScale;
    private final SettingGroup sgChestWarn;
    private final SettingGroup sgShulkerWarn;
    private final SettingGroup sgEnderWarn;
    private final Setting<Layout> layout;
    private final Setting<Boolean> textShadow;
    private final Setting<Boolean> showDoubleChests;
    private final Setting<Boolean> showShulkers;
    private final Setting<Boolean> showEnderChests;
    private final Setting<Double> scale;
    private final Setting<Alignment> alignment;
    private final Setting<LabelMode> labelMode;
    private final Setting<IconPosition> iconPosition;
    private final Setting<Double> iconScale;
    private final Setting<Double> iconGapSetting;
    private final Setting<SettingColor> labelColor;
    private final Setting<SettingColor> valueColor;
    private final Setting<SettingColor> separatorColor;
    private final Setting<Boolean> showBackground;
    private final Setting<SettingColor> backgroundColor;
    private final Setting<Integer> chestWarningThreshold;
    private final Setting<SettingColor> chestWarningColor;
    private final Setting<Integer> chestCriticalThreshold;
    private final Setting<SettingColor> chestCriticalColor;
    private final Setting<Integer> shulkerWarningThreshold;
    private final Setting<SettingColor> shulkerWarningColor;
    private final Setting<Integer> shulkerCriticalThreshold;
    private final Setting<SettingColor> shulkerCriticalColor;
    private final Setting<Integer> enderWarningThreshold;
    private final Setting<SettingColor> enderWarningColor;
    private final Setting<Integer> enderCriticalThreshold;
    private final Setting<SettingColor> enderCriticalColor;

    public LootLensHud() {
        super(INFO);
        this.sgGeneral = this.settings.getDefaultGroup();
        this.textScale = HudAppearance.addTextScale(this.sgGeneral);
        this.paddingScale = HudAppearance.addPaddingScale(this.sgGeneral);
        this.sgChestWarn = this.settings.createGroup("Chest Warnings");
        this.sgShulkerWarn = this.settings.createGroup("Shulker Warnings");
        this.sgEnderWarn = this.settings.createGroup("Ender Chest Warnings");
        this.layout = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("layout")).description("Inline: single line with separators. Stacked: one row per type. StackedIcons: stacked with item icons.")).defaultValue(Layout.Inline)).build());
        this.textShadow = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("text-shadow")).description("Enables a shadow/shader effect to make text pop more.")).defaultValue(true)).build());
        this.showDoubleChests = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-chests")).description("Show the double chest count.")).defaultValue(true)).build());
        this.showShulkers = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-shulkers")).description("Show the shulker box count.")).defaultValue(true)).build());
        this.showEnderChests = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-ender-chests")).description("Show the ender chest count.")).defaultValue(true)).build());
        this.scale = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("scale")).description("Scale of the HUD element.")).defaultValue(1.0).min(0.25).sliderRange(0.25, 4.0).build());
        this.alignment = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("alignment")).description("Align text within the element. Has no effect in Inline layout.")).defaultValue(Alignment.Left)).visible(() -> this.layout.get() != Layout.Inline)).build());
        this.labelMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("label-mode")).description("Show the item label as text, icon, or both.")).defaultValue(LabelMode.Both)).visible(() -> this.layout.get() == Layout.StackedIcons)).build());
        this.iconPosition = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("icon-position")).description("Where the icon appears relative to the text.")).defaultValue(IconPosition.Left)).visible(() -> this.layout.get() == Layout.StackedIcons && this.labelMode.get() != LabelMode.Text)).build());
        this.iconScale = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("icon-scale")).description("Scale of the item icons.")).defaultValue(1.5).min(0.5).sliderRange(0.5, 4.0).visible(() -> this.layout.get() == Layout.StackedIcons && this.labelMode.get() != LabelMode.Text)).build());
        this.iconGapSetting = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("icon-gap")).description("Gap in pixels between icon and text.")).defaultValue(4.0).min(0.0).sliderRange(0.0, 16.0).visible(() -> this.layout.get() == Layout.StackedIcons && this.labelMode.get() != LabelMode.Text)).build());
        this.labelColor = this.sgGeneral.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("label-color")).description("Color for labels.")).defaultValue(new SettingColor(170, 170, 170, 255)).build());
        this.valueColor = this.sgGeneral.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("value-color")).description("Color for values at zero count.")).defaultValue(new SettingColor(255, 255, 255, 255)).build());
        this.separatorColor = this.sgGeneral.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("separator-color")).description("Color of the | separators.")).defaultValue(new SettingColor(100, 100, 100, 255)).visible(() -> this.layout.get() == Layout.Inline)).build());
        this.showBackground = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("background")).description("Show a background behind the element.")).defaultValue(false)).build());
        this.backgroundColor = this.sgGeneral.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("background-color")).defaultValue(new SettingColor(0, 0, 0, 80)).visible(() -> this.showBackground.get())).build());
        this.chestWarningThreshold = this.sgChestWarn.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("warning-threshold")).defaultValue(3)).min(0).sliderRange(0, 64).build());
        this.chestWarningColor = this.sgChestWarn.add((Setting)((ColorSetting.Builder)new ColorSetting.Builder().name("warning-color")).defaultValue(new SettingColor(255, 165, 0, 255)).build());
        this.chestCriticalThreshold = this.sgChestWarn.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("critical-threshold")).defaultValue(6)).min(0).sliderRange(0, 64).build());
        this.chestCriticalColor = this.sgChestWarn.add((Setting)((ColorSetting.Builder)new ColorSetting.Builder().name("critical-color")).defaultValue(new SettingColor(255, 40, 40, 255)).build());
        this.shulkerWarningThreshold = this.sgShulkerWarn.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("warning-threshold")).defaultValue(2)).min(0).sliderRange(0, 64).build());
        this.shulkerWarningColor = this.sgShulkerWarn.add((Setting)((ColorSetting.Builder)new ColorSetting.Builder().name("warning-color")).defaultValue(new SettingColor(255, 165, 0, 255)).build());
        this.shulkerCriticalThreshold = this.sgShulkerWarn.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("critical-threshold")).defaultValue(4)).min(0).sliderRange(0, 64).build());
        this.shulkerCriticalColor = this.sgShulkerWarn.add((Setting)((ColorSetting.Builder)new ColorSetting.Builder().name("critical-color")).defaultValue(new SettingColor(255, 40, 40, 255)).build());
        this.enderWarningThreshold = this.sgEnderWarn.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("warning-threshold")).defaultValue(2)).min(0).sliderRange(0, 64).build());
        this.enderWarningColor = this.sgEnderWarn.add((Setting)((ColorSetting.Builder)new ColorSetting.Builder().name("warning-color")).defaultValue(new SettingColor(255, 165, 0, 255)).build());
        this.enderCriticalThreshold = this.sgEnderWarn.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("critical-threshold")).defaultValue(4)).min(0).sliderRange(0, 64).build());
        this.enderCriticalColor = this.sgEnderWarn.add((Setting)((ColorSetting.Builder)new ColorSetting.Builder().name("critical-color")).defaultValue(new SettingColor(255, 40, 40, 255)).build());
    }

    public void render(HudRenderer renderer) {
        LootLens module = (LootLens)Modules.get().get(LootLens.class);
        if (module == null) {
            this.setSize(0.0, 0.0);
            return;
        }
        switch (((Layout)((Object)this.layout.get())).ordinal()) {
            case 0: {
                this.renderInline(renderer, module);
                break;
            }
            case 1: {
                this.renderStacked(renderer, module, false);
                break;
            }
            case 2: {
                this.renderStacked(renderer, module, true);
            }
        }
    }

    private void renderInline(HudRenderer renderer, LootLens module) {
        double s = (Double)this.scale.get();
        boolean shadow = (Boolean)this.textShadow.get();
        ArrayList<String[]> segments = new ArrayList<String[]>();
        if (((Boolean)this.showDoubleChests.get()).booleanValue()) {
            segments.add(new String[]{"Chests: ", String.valueOf(module.getDoubleChestCount()), "chest"});
        }
        if (((Boolean)this.showShulkers.get()).booleanValue()) {
            segments.add(new String[]{"Shulkers: ", String.valueOf(module.getShulkerBoxCount()), "shulker"});
        }
        if (((Boolean)this.showEnderChests.get()).booleanValue()) {
            segments.add(new String[]{"Ender Chests: ", String.valueOf(module.getEnderChestCount()), "ender"});
        }
        if (segments.isEmpty()) {
            this.setSize(0.0, 0.0);
            return;
        }
        double padH = 4.0 * s * (Double)this.paddingScale.get();
        double padV = 2.0 * s * (Double)this.paddingScale.get();
        double lineHeight = renderer.textHeight(shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
        double sepW = renderer.textWidth(" | ", shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
        double totalTextW = 0.0;
        for (int i = 0; i < segments.size(); ++i) {
            totalTextW += renderer.textWidth(((String[])segments.get(i))[0], shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
            totalTextW += renderer.textWidth(((String[])segments.get(i))[1], shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
            if (i >= segments.size() - 1) continue;
            totalTextW += sepW;
        }
        double totalW = totalTextW + padH * 2.0;
        double totalH = lineHeight + padV * 2.0;
        if (((Boolean)this.showBackground.get()).booleanValue()) {
            renderer.quad((double)this.x, (double)this.y, totalW, totalH, (Color)this.backgroundColor.get());
        }
        double drawX = (double)this.x + padH;
        double drawY = (double)this.y + padV;
        for (int i = 0; i < segments.size(); ++i) {
            String label = ((String[])segments.get(i))[0];
            String value = ((String[])segments.get(i))[1];
            String type = ((String[])segments.get(i))[2];
            renderer.text(label, drawX, drawY, (Color)this.labelColor.get(), shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
            renderer.text(value, drawX += renderer.textWidth(label, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())), drawY, (Color)this.resolveColor(type, Integer.parseInt(value)), shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
            drawX += renderer.textWidth(value, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
            if (i >= segments.size() - 1) continue;
            renderer.text(" | ", drawX, drawY, (Color)this.separatorColor.get(), shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
            drawX += sepW;
        }
        this.setSize(totalW, totalH);
    }

    private void renderStacked(HudRenderer renderer, LootLens module, boolean withIcons) {
        double enderW = 0.0;
        double shulkerW = 0.0;
        double chestW = 0.0;
        double enderTextW = 0.0;
        boolean hasEnder;
        double effIconGap;
        double s = (Double)this.scale.get();
        double padH = 4.0 * s * (Double)this.paddingScale.get();
        double padV = 2.0 * s * (Double)this.paddingScale.get();
        double rowGap = 2.0 * s;
        boolean shadow = (Boolean)this.textShadow.get();
        double lineHeight = renderer.textHeight(shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
        double iconSz = withIcons ? 16.0 * (Double)this.iconScale.get() : 0.0;
        double iconGap = withIcons ? (Double)this.iconGapSetting.get() * s : 0.0;
        LabelMode mode = withIcons ? (LabelMode)((Object)this.labelMode.get()) : LabelMode.Text;
        IconPosition iconPos = withIcons ? (IconPosition)((Object)this.iconPosition.get()) : IconPosition.Left;
        boolean showIcon = withIcons && mode != LabelMode.Text;
        boolean showText = mode != LabelMode.Icon;
        boolean iconVertical = showIcon && (iconPos == IconPosition.Above || iconPos == IconPosition.Below);
        double d = effIconGap = showIcon && showText ? iconGap : 0.0;
        double statRowH = !showIcon ? lineHeight : (iconVertical ? iconSz + iconGap + lineHeight : Math.max(lineHeight, iconSz));
        String chestLabel = null;
        String chestValue = null;
        SettingColor chestColor = (SettingColor)this.valueColor.get();
        ItemStack chestIcon = ItemStack.EMPTY;
        if (((Boolean)this.showDoubleChests.get()).booleanValue()) {
            int count = module.getDoubleChestCount();
            chestLabel = showText ? "Chests: " : "";
            chestValue = String.valueOf(count);
            chestIcon = showIcon ? new ItemStack((ItemConvertible)Items.CHEST) : ItemStack.EMPTY;
            chestColor = this.resolveColor("chest", count);
        }
        String shulkerLabel = null;
        String shulkerValue = null;
        SettingColor shulkerColor = (SettingColor)this.valueColor.get();
        ItemStack shulkerIcon = ItemStack.EMPTY;
        if (((Boolean)this.showShulkers.get()).booleanValue()) {
            int count = module.getShulkerBoxCount();
            shulkerLabel = showText ? "Shulkers: " : "";
            shulkerValue = String.valueOf(count);
            shulkerIcon = showIcon ? new ItemStack((ItemConvertible)Items.SHULKER_BOX) : ItemStack.EMPTY;
            shulkerColor = this.resolveColor("shulker", count);
        }
        String enderLabel = null;
        String enderValue = null;
        SettingColor enderColor = (SettingColor)this.valueColor.get();
        ItemStack enderIcon = ItemStack.EMPTY;
        if (((Boolean)this.showEnderChests.get()).booleanValue()) {
            int count = module.getEnderChestCount();
            enderLabel = showText ? "Ender Chests: " : "";
            enderValue = String.valueOf(count);
            enderIcon = showIcon ? new ItemStack((ItemConvertible)Items.ENDER_CHEST) : ItemStack.EMPTY;
            enderColor = this.resolveColor("ender", count);
        }
        boolean hasChest = chestLabel != null;
        boolean hasShulker = shulkerLabel != null;
        boolean bl = hasEnder = enderLabel != null;
        if (!(hasChest || hasShulker || hasEnder)) {
            this.setSize(0.0, 0.0);
            return;
        }
        double chestTextW = hasChest ? renderer.textWidth(chestLabel, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())) + renderer.textWidth(chestValue, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())) : 0.0;
        double shulkerTextW = hasShulker ? renderer.textWidth(shulkerLabel, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())) + renderer.textWidth(shulkerValue, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())) : 0.0;
        double d2 = enderTextW = hasEnder ? renderer.textWidth(enderLabel, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())) + renderer.textWidth(enderValue, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())) : 0.0;
        if (!showIcon || iconVertical) {
            double d3 = hasChest ? (showIcon && !chestIcon.isEmpty() ? Math.max(iconSz, chestTextW) : chestTextW) : (chestW = 0.0);
            double d4 = hasShulker ? (showIcon && !shulkerIcon.isEmpty() ? Math.max(iconSz, shulkerTextW) : shulkerTextW) : (shulkerW = 0.0);
            enderW = hasEnder ? (showIcon && !enderIcon.isEmpty() ? Math.max(iconSz, enderTextW) : enderTextW) : 0.0;
        } else {
            double chestIconW = showIcon && !chestIcon.isEmpty() ? iconSz + effIconGap : 0.0;
            double shulkerIconW = showIcon && !shulkerIcon.isEmpty() ? iconSz + effIconGap : 0.0;
            double enderIconW = showIcon && !enderIcon.isEmpty() ? iconSz + effIconGap : 0.0;
            chestW = hasChest ? chestIconW + chestTextW : 0.0;
            shulkerW = hasShulker ? shulkerIconW + shulkerTextW : 0.0;
            enderW = hasEnder ? enderIconW + enderTextW : 0.0;
        }
        double contentW = Math.max(chestW, Math.max(shulkerW, enderW));
        if (showIcon && !showText) {
            contentW = Math.max(contentW, iconSz);
        }
        double totalW = contentW + padH * 2.0;
        double totalH = padV;
        if (hasChest) {
            totalH += statRowH + rowGap;
        }
        if (hasShulker) {
            totalH += statRowH + rowGap;
        }
        if (hasEnder) {
            totalH += statRowH + rowGap;
        }
        totalH -= rowGap;
        totalH += padV;
        Alignment align = (Alignment)((Object)this.alignment.get());
        boolean rightAlign = align == Alignment.Right;
        boolean centerAlign = align == Alignment.Center;
        double curY = (double)this.y + padV;
        if (hasChest) {
            this.drawStatRow(renderer, s, this.x, curY, totalW, padH, statRowH, lineHeight, rightAlign, centerAlign, chestW, chestTextW, chestIcon, iconSz, effIconGap, iconPos, chestLabel, chestValue, (SettingColor)this.labelColor.get(), chestColor, shadow);
            curY += statRowH + rowGap;
        }
        if (hasShulker) {
            this.drawStatRow(renderer, s, this.x, curY, totalW, padH, statRowH, lineHeight, rightAlign, centerAlign, shulkerW, shulkerTextW, shulkerIcon, iconSz, effIconGap, iconPos, shulkerLabel, shulkerValue, (SettingColor)this.labelColor.get(), shulkerColor, shadow);
            curY += statRowH + rowGap;
        }
        if (hasEnder) {
            this.drawStatRow(renderer, s, this.x, curY, totalW, padH, statRowH, lineHeight, rightAlign, centerAlign, enderW, enderTextW, enderIcon, iconSz, effIconGap, iconPos, enderLabel, enderValue, (SettingColor)this.labelColor.get(), enderColor, shadow);
        }
        this.setSize(totalW, totalH);
    }

    private SettingColor resolveColor(String type, int count) {
        return switch (type) {
            case "chest" -> {
                if (count >= (Integer)this.chestCriticalThreshold.get()) {
                    yield (SettingColor)this.chestCriticalColor.get();
                }
                if (count >= (Integer)this.chestWarningThreshold.get()) {
                    yield (SettingColor)this.chestWarningColor.get();
                }
                yield (SettingColor)this.valueColor.get();
            }
            case "shulker" -> {
                if (count >= (Integer)this.shulkerCriticalThreshold.get()) {
                    yield (SettingColor)this.shulkerCriticalColor.get();
                }
                if (count >= (Integer)this.shulkerWarningThreshold.get()) {
                    yield (SettingColor)this.shulkerWarningColor.get();
                }
                yield (SettingColor)this.valueColor.get();
            }
            case "ender" -> {
                if (count >= (Integer)this.enderCriticalThreshold.get()) {
                    yield (SettingColor)this.enderCriticalColor.get();
                }
                if (count >= (Integer)this.enderWarningThreshold.get()) {
                    yield (SettingColor)this.enderWarningColor.get();
                }
                yield (SettingColor)this.valueColor.get();
            }
            default -> (SettingColor)this.valueColor.get();
        };
    }

    private void drawStatRow(HudRenderer renderer, double s, double rx, double ry, double totalW, double padH, double rowH, double lineHeight, boolean rightAlign, boolean centerAlign, double lineW, double textW, ItemStack icon, double iconSz, double iconGap, IconPosition iconPos, String label, String value, SettingColor lColor, SettingColor vColor, boolean shadow) {
        boolean hasIcon;
        boolean bl = hasIcon = !icon.isEmpty();
        if (((Boolean)this.showBackground.get()).booleanValue()) {
            renderer.quad(rx, ry - 1.0, totalW, rowH + 2.0, (Color)this.backgroundColor.get());
        }
        if (!hasIcon || iconPos == IconPosition.Left || iconPos == IconPosition.Right) {
            double textY = ry + (rowH - lineHeight) / 2.0;
            double iconY = ry + (rowH - iconSz) / 2.0;
            if (rightAlign) {
                double cx = rx + totalW - padH;
                if (iconPos == IconPosition.Right && hasIcon) {
                    renderer.item(icon, (int)(cx - iconSz), (int)iconY, ((Double)this.iconScale.get()).floatValue(), false);
                    cx -= iconSz + iconGap;
                }
                if (value != null && !value.isEmpty()) {
                    renderer.text(value, cx -= renderer.textWidth(value, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())), textY, (Color)vColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
                if (label != null && !label.isEmpty()) {
                    renderer.text(label, cx -= renderer.textWidth(label, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())), textY, (Color)lColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
                if (iconPos == IconPosition.Left && hasIcon) {
                    renderer.item(icon, (int)(cx -= iconGap + iconSz), (int)iconY, ((Double)this.iconScale.get()).floatValue(), false);
                }
            } else {
                double cx;
                double d = cx = centerAlign ? rx + (totalW - lineW) / 2.0 : rx + padH;
                if (iconPos == IconPosition.Left && hasIcon) {
                    renderer.item(icon, (int)cx, (int)iconY, ((Double)this.iconScale.get()).floatValue(), false);
                    cx += iconSz + iconGap;
                }
                if (label != null && !label.isEmpty()) {
                    renderer.text(label, cx, textY, (Color)lColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                    cx += renderer.textWidth(label, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
                if (value != null && !value.isEmpty()) {
                    renderer.text(value, cx, textY, (Color)vColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                    cx += renderer.textWidth(value, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
                if (iconPos == IconPosition.Right && hasIcon) {
                    renderer.item(icon, (int)(cx += iconGap), (int)(ry + (rowH - iconSz) / 2.0), ((Double)this.iconScale.get()).floatValue(), false);
                }
            }
        } else {
            double iconX;
            double textY;
            double iconY;
            if (iconPos == IconPosition.Above) {
                iconY = ry;
                textY = ry + iconSz + iconGap;
            } else {
                textY = ry;
                iconY = ry + lineHeight + iconGap;
            }
            if (rightAlign) {
                iconX = rx + totalW - padH - iconSz;
            } else if (centerAlign) {
                iconX = rx + (totalW - iconSz) / 2.0;
            } else {
                iconX = rx + padH + (textW - iconSz) / 2.0;
                if (iconX < rx + padH) {
                    iconX = rx + padH;
                }
            }
            if (hasIcon) {
                renderer.item(icon, (int)iconX, (int)iconY, ((Double)this.iconScale.get()).floatValue(), false);
            }
            if (rightAlign) {
                double cx = rx + totalW - padH;
                if (value != null && !value.isEmpty()) {
                    renderer.text(value, cx -= renderer.textWidth(value, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())), textY, (Color)vColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
                if (label != null && !label.isEmpty()) {
                    renderer.text(label, cx -= renderer.textWidth(label, shadow, HudAppearance.textScale(s, (Double)this.textScale.get())), textY, (Color)lColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
            } else {
                double cx;
                double d = cx = centerAlign ? rx + (totalW - textW) / 2.0 : rx + padH;
                if (label != null && !label.isEmpty()) {
                    renderer.text(label, cx, textY, (Color)lColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                    cx += renderer.textWidth(label, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
                if (value != null && !value.isEmpty()) {
                    renderer.text(value, cx, textY, (Color)vColor, shadow, HudAppearance.textScale(s, (Double)this.textScale.get()));
                }
            }
        }
    }

    public static enum Layout {
        Inline,
        Stacked,
        StackedIcons;

    }

    public static enum Alignment {
        Left,
        Center,
        Right;

    }

    public static enum LabelMode {
        Text,
        Icon,
        Both;

    }

    public static enum IconPosition {
        Left,
        Right,
        Above,
        Below;

    }
}

