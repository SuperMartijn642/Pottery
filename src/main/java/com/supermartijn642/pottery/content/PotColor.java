package com.supermartijn642.pottery.content;

import com.supermartijn642.pottery.Pottery;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.Tags;

import java.util.Locale;

/**
 * Created 27/11/2023 by SuperMartijn642
 */
public enum PotColor {
    BLANK(null, 0, 100, 0, null),
    WHITE("White", 0, 0, 25, Tags.Items.DYES_WHITE),
    ORANGE("Orange", 0, 130, 0, Tags.Items.DYES_ORANGE),
    MAGENTA("Magenta", -70, 115, 0, Tags.Items.DYES_MAGENTA),
    LIGHT_BLUE("Light Blue", -170, 110, 0, Tags.Items.DYES_LIGHT_BLUE),
    YELLOW("Yellow", 35, 120, 0, Tags.Items.DYES_YELLOW),
    LIME("Lime", 75, 125, 0, Tags.Items.DYES_LIME),
    PINK("Pink", -35, 115, 5, Tags.Items.DYES_PINK),
    GRAY("Gray", 0, 0, -25, Tags.Items.DYES_GRAY),
    LIGHT_GRAY("Light Gray", 0, 0, 0, Tags.Items.DYES_LIGHT_GRAY),
    CYAN("Cyan", 155, 100, 0, Tags.Items.DYES_CYAN),
    PURPLE("Purple", -95, 120, 0, Tags.Items.DYES_PURPLE),
    BLUE("Blue", -145, 115, -5, Tags.Items.DYES_BLUE),
    BROWN("Brown", 0, 125, -30, Tags.Items.DYES_BROWN),
    GREEN("Green", 95, 120, -20, Tags.Items.DYES_GREEN),
    RED("Red", -10, 140, -20, Tags.Items.DYES_RED),
    BLACK("Black", 0, 0, -60, Tags.Items.DYES_BLACK);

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
        Identifier texture = pattern.withPrefix("entity/decorated_pot/");
        if(this == BLANK)
            return texture;

        return Identifier.fromNamespaceAndPath(Pottery.MODID, "patterns/" + this.getIdentifier() + "/" + texture.getNamespace() + "/" + texture.getPath().substring("entity/decorated_pot/".length()));
    }

    public int shiftColor(int argb){
        float[] hsb = rgbToHsb((argb >> 16) & 0xff, (argb >> 8) & 0xff, argb & 0xff);
        hsb[0] += this.hueShift / 360f;
        hsb[0] %= 1;
        hsb[1] *= this.saturationShift / 100f;
        hsb[1] = Math.max(0, Math.min(1, hsb[1]));
        hsb[2] *= 1 + this.brightnessShift / 100f;
        hsb[2] = Math.max(0, Math.min(1, hsb[2]));
        return (argb & 0xff000000) | hsbToRgb(hsb[0], hsb[1], hsb[2]);
    }

    public static boolean isClayColor(int argb){
        return isClayColor(rgbToHsb((argb >> 16) & 0xff, (argb >> 8) & 0xff, argb & 0xff));
    }

    private static boolean isClayColor(float[] hsb){
        return hsb[0] >= 0 && hsb[0] <= 0.13f
            && hsb[1] >= 0.2f && hsb[1] <= 0.85f
            && hsb[2] >= 0.1f;
    }

    // Same values as java.awt.Color#RGBtoHSB
    private static float[] rgbToHsb(int r, int g, int b){
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        float brightness = max / 255f;
        float saturation = max != 0 ? (max - min) / (float)max : 0;
        float hue;
        if(saturation == 0)
            hue = 0;
        else{
            float redc = (max - r) / (float)(max - min);
            float greenc = (max - g) / (float)(max - min);
            float bluec = (max - b) / (float)(max - min);
            if(r == max)
                hue = bluec - greenc;
            else if(g == max)
                hue = 2f + redc - bluec;
            else
                hue = 4f + greenc - redc;
            hue /= 6f;
            if(hue < 0)
                hue += 1f;
        }
        return new float[]{hue, saturation, brightness};
    }

    // Same values as java.awt.Color#HSBtoRGB
    private static int hsbToRgb(float hue, float saturation, float brightness){
        int r = 0, g = 0, b = 0;
        if(saturation == 0)
            r = g = b = (int)(brightness * 255f + 0.5f);
        else{
            float h = (hue - (float)Math.floor(hue)) * 6f;
            float f = h - (float)Math.floor(h);
            float p = brightness * (1f - saturation);
            float q = brightness * (1f - saturation * f);
            float t = brightness * (1f - saturation * (1f - f));
            switch((int)h){
                case 0 -> {
                    r = (int)(brightness * 255f + 0.5f);
                    g = (int)(t * 255f + 0.5f);
                    b = (int)(p * 255f + 0.5f);
                }
                case 1 -> {
                    r = (int)(q * 255f + 0.5f);
                    g = (int)(brightness * 255f + 0.5f);
                    b = (int)(p * 255f + 0.5f);
                }
                case 2 -> {
                    r = (int)(p * 255f + 0.5f);
                    g = (int)(brightness * 255f + 0.5f);
                    b = (int)(t * 255f + 0.5f);
                }
                case 3 -> {
                    r = (int)(p * 255f + 0.5f);
                    g = (int)(q * 255f + 0.5f);
                    b = (int)(brightness * 255f + 0.5f);
                }
                case 4 -> {
                    r = (int)(t * 255f + 0.5f);
                    g = (int)(p * 255f + 0.5f);
                    b = (int)(brightness * 255f + 0.5f);
                }
                case 5 -> {
                    r = (int)(brightness * 255f + 0.5f);
                    g = (int)(p * 255f + 0.5f);
                    b = (int)(q * 255f + 0.5f);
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
