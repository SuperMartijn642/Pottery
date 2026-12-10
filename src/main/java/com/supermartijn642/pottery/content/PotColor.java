package com.supermartijn642.pottery.content;

import com.supermartijn642.pottery.Pottery;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

import java.util.Locale;

/**
 * Created 27/11/2023 by SuperMartijn642
 */
public enum PotColor {
    BLANK(null, 0, 100, 0, null),
    WHITE("White", 0, 0, 25, ConventionalItemTags.WHITE_DYES),
    ORANGE("Orange", 0, 130, 0, ConventionalItemTags.ORANGE_DYES),
    MAGENTA("Magenta", -70, 115, 0, ConventionalItemTags.MAGENTA_DYES),
    LIGHT_BLUE("Light Blue", -170, 110, 0, ConventionalItemTags.LIGHT_BLUE_DYES),
    YELLOW("Yellow", 35, 120, 0, ConventionalItemTags.YELLOW_DYES),
    LIME("Lime", 75, 125, 0, ConventionalItemTags.LIME_DYES),
    PINK("Pink", -35, 115, 5, ConventionalItemTags.PINK_DYES),
    GRAY("Gray", 0, 0, -25, ConventionalItemTags.GRAY_DYES),
    LIGHT_GRAY("Light Gray", 0, 0, 0, ConventionalItemTags.LIGHT_GRAY_DYES),
    CYAN("Cyan", 155, 100, 0, ConventionalItemTags.CYAN_DYES),
    PURPLE("Purple", -95, 120, 0, ConventionalItemTags.PURPLE_DYES),
    BLUE("Blue", -145, 115, -5, ConventionalItemTags.BLUE_DYES),
    BROWN("Brown", 0, 125, -30, ConventionalItemTags.BROWN_DYES),
    GREEN("Green", 95, 120, -20, ConventionalItemTags.GREEN_DYES),
    RED("Red", -10, 140, -20, ConventionalItemTags.RED_DYES),
    BLACK("Black", 0, 0, -60, ConventionalItemTags.BLACK_DYES);

    private final String identifier;
    private final String translation;
    private final int hueShift, saturationShift, brightnessShift;
    private final TagKey<Item> dyeIngredient;

    PotColor(String translation, int hueShift, int saturationShift, int brightnessShift, TagKey<Item> dyeIngredient){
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

    public TagKey<Item> getDyeIngredient(){
        return this.dyeIngredient;
    }

    public Identifier getPatternLocation(Identifier pattern){
        if(this == BLANK)
            return pattern.withPrefix("entity/decorated_pot/");
        return Identifier.fromNamespaceAndPath(Pottery.MODID, "patterns/" + this.getIdentifier() + "/" + pattern.getNamespace() + "/" + pattern.getPath());
    }

    public int shiftColor(int argb){
        int red = argb >> 16 & 255, green = argb >> 8 & 255, blue = argb & 255;
        float[] hsb = rgbToHsb(red, green, blue);
        hsb[0] += this.hueShift / 360f;
        hsb[0] %= 1;
        hsb[1] *= this.saturationShift / 100f;
        hsb[1] = Math.max(0, Math.min(1, hsb[1]));
        hsb[2] *= 1 + this.brightnessShift / 100f;
        hsb[2] = Math.max(0, Math.min(1, hsb[2]));
        return hsbToRgb(hsb[0], hsb[1], hsb[2]);
    }

    public static boolean isClayColor(int argb){
        float[] hsb = rgbToHsb(argb >> 16 & 255, argb >> 8 & 255, argb & 255);
        return isClayColor(hsb);
    }

    private static boolean isClayColor(float[] hsb){
        return (hsb[0] <= 0.1f || hsb[0] >= 0.95f) && hsb[1] >= 0.2f && hsb[1] <= 0.9f && hsb[2] >= 0.15f;
    }

    private static float[] rgbToHsb(int red, int green, int blue){
        int max = Math.max(red, Math.max(green, blue));
        int min = Math.min(red, Math.min(green, blue));
        float brightness = max / 255f;
        float saturation = max != 0 ? (max - min) / (float)max : 0;
        float hue;
        if(saturation == 0)
            hue = 0;
        else{
            float redc = (max - red) / (float)(max - min);
            float greenc = (max - green) / (float)(max - min);
            float bluec = (max - blue) / (float)(max - min);
            if(red == max)
                hue = bluec - greenc;
            else if(green == max)
                hue = 2f + redc - bluec;
            else
                hue = 4f + greenc - redc;
            hue /= 6f;
            if(hue < 0)
                hue += 1f;
        }
        return new float[]{hue, saturation, brightness};
    }

    private static int hsbToRgb(float hue, float saturation, float brightness){
        int red = 0, green = 0, blue = 0;
        if(saturation == 0)
            red = green = blue = (int)(brightness * 255f + 0.5f);
        else{
            float h = (hue - (float)Math.floor(hue)) * 6f;
            float f = h - (float)Math.floor(h);
            float p = brightness * (1f - saturation);
            float q = brightness * (1f - saturation * f);
            float t = brightness * (1f - saturation * (1f - f));
            switch((int)h){
                case 0 -> {
                    red = (int)(brightness * 255f + 0.5f);
                    green = (int)(t * 255f + 0.5f);
                    blue = (int)(p * 255f + 0.5f);
                }
                case 1 -> {
                    red = (int)(q * 255f + 0.5f);
                    green = (int)(brightness * 255f + 0.5f);
                    blue = (int)(p * 255f + 0.5f);
                }
                case 2 -> {
                    red = (int)(p * 255f + 0.5f);
                    green = (int)(brightness * 255f + 0.5f);
                    blue = (int)(t * 255f + 0.5f);
                }
                case 3 -> {
                    red = (int)(p * 255f + 0.5f);
                    green = (int)(q * 255f + 0.5f);
                    blue = (int)(brightness * 255f + 0.5f);
                }
                case 4 -> {
                    red = (int)(t * 255f + 0.5f);
                    green = (int)(p * 255f + 0.5f);
                    blue = (int)(brightness * 255f + 0.5f);
                }
                case 5 -> {
                    red = (int)(brightness * 255f + 0.5f);
                    green = (int)(p * 255f + 0.5f);
                    blue = (int)(q * 255f + 0.5f);
                }
            }
        }
        return 0xff000000 | red << 16 | green << 8 | blue;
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
