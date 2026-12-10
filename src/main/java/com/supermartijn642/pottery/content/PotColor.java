package com.supermartijn642.pottery.content;

import com.supermartijn642.pottery.Pottery;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Created 27/11/2023 by SuperMartijn642
 */
public enum PotColor {
    BLANK(null, 0, 100, 0, null),
    WHITE("White", 0, 0, 25, () -> Ingredient.of(Items.WHITE_DYE)),
    ORANGE("Orange", 0, 130, 0, () -> Ingredient.of(Items.ORANGE_DYE)),
    MAGENTA("Magenta", -70, 115, 0, () -> Ingredient.of(Items.MAGENTA_DYE)),
    LIGHT_BLUE("Light Blue", -170, 110, 0, () -> Ingredient.of(Items.LIGHT_BLUE_DYE)),
    YELLOW("Yellow", 35, 120, 0, () -> Ingredient.of(Items.YELLOW_DYE)),
    LIME("Lime", 75, 125, 0, () -> Ingredient.of(Items.LIME_DYE)),
    PINK("Pink", -35, 115, 5, () -> Ingredient.of(Items.PINK_DYE)),
    GRAY("Gray", 0, 0, -25, () -> Ingredient.of(Items.GRAY_DYE)),
    LIGHT_GRAY("Light Gray", 0, 0, 0, () -> Ingredient.of(Items.LIGHT_GRAY_DYE)),
    CYAN("Cyan", 155, 100, 0, () -> Ingredient.of(Items.CYAN_DYE)),
    PURPLE("Purple", -95, 120, 0, () -> Ingredient.of(Items.PURPLE_DYE)),
    BLUE("Blue", -145, 115, -5, () -> Ingredient.of(Items.BLUE_DYE)),
    BROWN("Brown", 0, 125, -30, () -> Ingredient.of(Items.BROWN_DYE)),
    GREEN("Green", 95, 120, -20, () -> Ingredient.of(Items.GREEN_DYE)),
    RED("Red", -10, 140, -20, () -> Ingredient.of(Items.RED_DYE)),
    BLACK("Black", 0, 0, -60, () -> Ingredient.of(Items.BLACK_DYE));

    // Range around the terracotta colors of the vanilla pottery patterns
    private static final float CLAY_MIN_HUE = 340, CLAY_MAX_HUE = 35;
    private static final float CLAY_MIN_SATURATION = 0.2f, CLAY_MAX_SATURATION = 0.8f;
    private static final float CLAY_MIN_BRIGHTNESS = 0.1f, CLAY_MAX_BRIGHTNESS = 0.95f;

    private final String identifier;
    private final String translation;
    private final int hueShift, saturationShift, brightnessShift;
    private final Supplier<Ingredient> dyeIngredient;

    PotColor(String translation, int hueShift, int saturationShift, int brightnessShift, Supplier<Ingredient> dyeIngredient){
        this.dyeIngredient = dyeIngredient;
        this.identifier = this.name().toLowerCase(Locale.ROOT);
        this.translation = translation;
        this.hueShift = hueShift;
        this.saturationShift = saturationShift;
        this.brightnessShift = brightnessShift;
    }

    public String getIdentifier(){
        return this.identifier;
    }

    public String getTranslation(){
        return this.translation;
    }

    public int getHueShift(){
        return this.hueShift;
    }

    public int getSaturationShift(){
        return this.saturationShift;
    }

    public int getBrightnessShift(){
        return this.brightnessShift;
    }

    public Ingredient getDyeIngredient(){
        return this.dyeIngredient.get();
    }

    public ResourceLocation getPatternLocation(ResourceKey<String> key){
        ResourceLocation texture = DecoratedPotPatterns.location(key);
        if(this == BLANK)
            return texture;

        return this.getPatternLocation(new ResourceLocation(texture.getNamespace(), texture.getPath().substring("entity/decorated_pot/".length())));
    }

    public ResourceLocation getPatternLocation(ResourceLocation pattern){
        if(this == BLANK)
            return new ResourceLocation(pattern.getNamespace(), "entity/decorated_pot/" + pattern.getPath());
        return new ResourceLocation(Pottery.MODID, "patterns/" + this.getIdentifier() + "/" + pattern.getNamespace() + "/" + pattern.getPath());
    }

    public int shiftColor(int argb){
        float[] hsb = rgbToHsb(argb);
        hsb[0] += this.hueShift / 360f;
        hsb[0] %= 1;
        hsb[1] *= this.saturationShift / 100f;
        hsb[1] = Math.max(0, Math.min(1, hsb[1]));
        hsb[2] *= 1 + this.brightnessShift / 100f;
        hsb[2] = Math.max(0, Math.min(1, hsb[2]));
        return (argb & 0xff000000) | hsbToRgb(hsb[0], hsb[1], hsb[2]);
    }

    public static boolean isClayColor(int argb){
        return isClayColor(rgbToHsb(argb));
    }

    private static boolean isClayColor(float[] hsb){
        float hue = hsb[0] * 360;
        return (hue <= CLAY_MAX_HUE || hue >= CLAY_MIN_HUE)
            && hsb[1] >= CLAY_MIN_SATURATION && hsb[1] <= CLAY_MAX_SATURATION
            && hsb[2] >= CLAY_MIN_BRIGHTNESS && hsb[2] <= CLAY_MAX_BRIGHTNESS;
    }

    /**
     * Copied from {@link java.awt.Color#RGBtoHSB(int, int, int, float[])} to not depend on java.awt at runtime.
     */
    private static float[] rgbToHsb(int argb){
        int r = (argb >> 16) & 0xff, g = (argb >> 8) & 0xff, b = argb & 0xff;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        float brightness = max / 255f;
        float saturation = max == 0 ? 0 : (float)(max - min) / (float)max;
        float hue = 0;
        if(saturation != 0){
            float redc = (float)(max - r) / (float)(max - min);
            float greenc = (float)(max - g) / (float)(max - min);
            float bluec = (float)(max - b) / (float)(max - min);
            if(r == max)
                hue = bluec - greenc;
            else if(g == max)
                hue = 2 + redc - bluec;
            else
                hue = 4 + greenc - redc;
            hue /= 6;
            if(hue < 0)
                hue += 1;
        }
        return new float[]{hue, saturation, brightness};
    }

    /**
     * Copied from {@link java.awt.Color#HSBtoRGB(float, float, float)} to not depend on java.awt at runtime.
     */
    private static int hsbToRgb(float hue, float saturation, float brightness){
        int r = 0, g = 0, b = 0;
        if(saturation == 0)
            r = g = b = (int)(brightness * 255 + 0.5f);
        else{
            float h = (hue - (float)Math.floor(hue)) * 6;
            float f = h - (float)Math.floor(h);
            float p = brightness * (1 - saturation);
            float q = brightness * (1 - saturation * f);
            float t = brightness * (1 - (saturation * (1 - f)));
            switch((int)h){
                case 0 -> {
                    r = (int)(brightness * 255 + 0.5f);
                    g = (int)(t * 255 + 0.5f);
                    b = (int)(p * 255 + 0.5f);
                }
                case 1 -> {
                    r = (int)(q * 255 + 0.5f);
                    g = (int)(brightness * 255 + 0.5f);
                    b = (int)(p * 255 + 0.5f);
                }
                case 2 -> {
                    r = (int)(p * 255 + 0.5f);
                    g = (int)(brightness * 255 + 0.5f);
                    b = (int)(t * 255 + 0.5f);
                }
                case 3 -> {
                    r = (int)(p * 255 + 0.5f);
                    g = (int)(q * 255 + 0.5f);
                    b = (int)(brightness * 255 + 0.5f);
                }
                case 4 -> {
                    r = (int)(t * 255 + 0.5f);
                    g = (int)(p * 255 + 0.5f);
                    b = (int)(brightness * 255 + 0.5f);
                }
                case 5 -> {
                    r = (int)(brightness * 255 + 0.5f);
                    g = (int)(p * 255 + 0.5f);
                    b = (int)(q * 255 + 0.5f);
                }
            }
        }
        return (r << 16) | (g << 8) | b;
    }

    public static DyeColor dyeForColor(PotColor color){
        return switch(color){
            case WHITE -> DyeColor.WHITE;
            case ORANGE -> DyeColor.ORANGE;
            case MAGENTA -> DyeColor.MAGENTA;
            case LIGHT_BLUE -> DyeColor.LIGHT_BLUE;
            case YELLOW -> DyeColor.YELLOW;
            case LIME -> DyeColor.LIME;
            case PINK -> DyeColor.PINK;
            case GRAY -> DyeColor.GRAY;
            case LIGHT_GRAY -> DyeColor.LIGHT_GRAY;
            case CYAN -> DyeColor.CYAN;
            case PURPLE -> DyeColor.PURPLE;
            case BLUE -> DyeColor.BLUE;
            case BROWN -> DyeColor.BROWN;
            case GREEN -> DyeColor.GREEN;
            case RED -> DyeColor.RED;
            case BLACK -> DyeColor.BLACK;
            default -> null;
        };
    }

    public static PotColor colorForDye(DyeColor dye){
        return switch(dye){
            case WHITE -> WHITE;
            case ORANGE -> ORANGE;
            case MAGENTA -> MAGENTA;
            case LIGHT_BLUE -> LIGHT_BLUE;
            case YELLOW -> YELLOW;
            case LIME -> LIME;
            case PINK -> PINK;
            case GRAY -> GRAY;
            case LIGHT_GRAY -> LIGHT_GRAY;
            case CYAN -> CYAN;
            case PURPLE -> PURPLE;
            case BLUE -> BLUE;
            case BROWN -> BROWN;
            case GREEN -> GREEN;
            case RED -> RED;
            case BLACK -> BLACK;
            //noinspection UnnecessaryDefault other mods might add new entries to the DyeColor enum
            default -> null;
        };
    }
}
