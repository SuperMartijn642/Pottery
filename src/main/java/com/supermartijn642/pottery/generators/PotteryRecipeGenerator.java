package com.supermartijn642.pottery.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.supermartijn642.core.generator.AdvancementGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.ResourceGenerator;
import com.supermartijn642.core.generator.ResourceType;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.pottery.Pottery;
import com.supermartijn642.pottery.content.PotColor;
import com.supermartijn642.pottery.content.PotType;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Created 01/12/2023 by SuperMartijn642
 */
public class PotteryRecipeGenerator extends ResourceGenerator {

    private final Map<Identifier,RecipeBuilder> recipes = new LinkedHashMap<>();
    private final Advancements advancements;

    public PotteryRecipeGenerator(ResourceCache cache){
        super(Pottery.MODID, cache);
        this.advancements = new Advancements(this.modid, cache);
    }

    @Override
    public String getName(){
        return this.modName + " Recipe Generator";
    }

    public RecipeBuilder recipe(String location){
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, this.modid, "recipe", location, ".json");
        return this.recipes.computeIfAbsent(Identifier.fromNamespaceAndPath(this.modid, location), i -> new RecipeBuilder());
    }

    @Override
    public void generate(){
        for(PotType type : PotType.values()){
            for(PotColor color : PotColor.values()){
                RecipeBuilder recipe = this.recipe(type.getIdentifier(color));
                switch(type){
                    case DEFAULT -> recipe.pattern(
                        " # ",
                        "# #",
                        " # "
                    ).sherds(7, 3, 5, 1);
                    case BASE -> recipe.pattern(
                        "###",
                        " # "
                    ).sherds(4, 0, 2, 1);
                    case SEALED -> recipe.pattern(
                            " P ",
                            "# #",
                            "#B#"
                        ).sherds(8, 6, 5, 3)
                        .input('P', Items.STONE_PRESSURE_PLATE, Items.POLISHED_BLACKSTONE_PRESSURE_PLATE)
                        .input('B', Items.BRICK);
                    case WIDE -> recipe.pattern(
                            "# #",
                            "#B#"
                        ).sherds(5, 3, 2, 0)
                        .input('B', Items.BRICK);
                    case TALL -> recipe.pattern(
                            "# #",
                            "# #",
                            " B "
                        ).sherds(5, 3, 2, 0)
                        .input('B', Items.BRICK);
                    case SMALL -> recipe.pattern(
                        " # ",
                        "###"
                    ).sherds(4, 3, 5, 1);
                }
                if(color != PotColor.BLANK)
                    recipe.dye(color.getDyeIngredient());
                recipe.input('#', ItemTags.DECORATED_POT_INGREDIENTS)
                    .output(type.getItem(color));
            }
        }
    }

    @Override
    public void save(){
        DynamicOps<JsonElement> ops = ResourceGenerator.registryAccess.createSerializationContext(JsonOps.INSTANCE);
        for(Map.Entry<Identifier,RecipeBuilder> entry : this.recipes.entrySet()){
            Identifier location = entry.getKey();
            RecipeBuilder recipe = entry.getValue();

            // Convert the recipe to json
            JsonObject json = new JsonObject();
            json.addProperty("type", "pottery:pot");
            JsonArray sherds = new JsonArray(4);
            sherds.add(recipe.sherdIndices[0]);
            sherds.add(recipe.sherdIndices[1]);
            sherds.add(recipe.sherdIndices[2]);
            sherds.add(recipe.sherdIndices[3]);
            json.add("sherds", sherds);
            if(recipe.dyeIngredient != null)
                json.add("dye_ingredient", Ingredient.CODEC.encodeStart(ops, recipe.dyeIngredient).getOrThrow());
            JsonObject recipeJson = new JsonObject();
            recipeJson.addProperty("show_notification", true);
            JsonArray pattern = new JsonArray();
            Arrays.stream(recipe.pattern).forEach(pattern::add);
            recipeJson.add("pattern", pattern);
            JsonObject keys = new JsonObject();
            recipe.inputs.forEach((key, ingredient) -> {
                if(ingredient.size() == 1)
                    keys.addProperty(key.toString(), ingredient.getFirst());
                else{
                    JsonArray arr = new JsonArray(ingredient.size());
                    ingredient.forEach(arr::add);
                    keys.add(key.toString(), arr);
                }
            });
            recipeJson.add("key", keys);
            JsonObject result = new JsonObject();
            result.addProperty("id", Registries.ITEMS.getIdentifier(recipe.output).toString());
            recipeJson.add("result", result);
            json.add("recipe", recipeJson);

            // Save the recipe
            this.cache.saveJsonResource(ResourceType.DATA, json, location.getNamespace(), "recipe", location.getPath());
        }

        // Generate the recipe unlock advancements
        this.advancements.generate();
        this.advancements.save();
    }

    private static class RecipeBuilder {
        private String[] pattern;
        private int[] sherdIndices;
        private final Map<Character,List<String>> inputs = new LinkedHashMap<>();
        private Ingredient dyeIngredient;
        private Item output;

        public RecipeBuilder pattern(String... pattern){
            if(pattern.length == 0 || pattern.length > 3)
                throw new IllegalArgumentException("Pattern must consist of 1 to 3 lines!");
            int width = pattern[0].length();
            for(String s : pattern){
                if(s.length() != width)
                    throw new IllegalArgumentException("All lines in the pattern must have the same length!");
                if(s.length() == 0 || s.length() > 3)
                    throw new IllegalArgumentException("Pattern must have a width of 1 to 3 characters!");
            }
            this.pattern = pattern;
            return this;
        }

        public RecipeBuilder sherds(int front, int left, int right, int back){
            this.sherdIndices = new int[]{front, left, right, back};
            return this;
        }

        private RecipeBuilder input(char key, String... input){
            if(this.inputs.put(key, Arrays.asList(input)) != null)
                throw new IllegalArgumentException("Duplicate input for character '" + key + "'!");
            return this;
        }

        public RecipeBuilder input(char key, ItemLike... items){
            return this.input(key, Arrays.stream(items).map(ItemLike::asItem).map(Registries.ITEMS::getIdentifier).map(Identifier::toString).toArray(String[]::new));
        }

        public RecipeBuilder input(char key, TagKey<Item> tag){
            return this.input(key, "#" + tag.location());
        }

        public RecipeBuilder dye(Ingredient ingredient){
            this.dyeIngredient = ingredient;
            return this;
        }

        public RecipeBuilder dye(Item dye){
            this.dye(Ingredient.of(dye));
            return this;
        }

        public RecipeBuilder dye(TagKey<Item> tag){
            this.dye(Ingredient.of(ResourceGenerator.registryAccess.getOrThrow(tag)));
            return this;
        }

        public RecipeBuilder output(Item output){
            this.output = output;
            return this;
        }
    }

    private final class Advancements extends AdvancementGenerator {

        public Advancements(String modid, ResourceCache cache){
            super(modid, cache);
        }

        @Override
        public void generate(){
            // The holder owner must be the root registry lookup, wrappers don't count as the same owner when serializing
            HolderLookup.RegistryLookup<Recipe<?>> recipeLookup = ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.RECIPE);
            while(recipeLookup instanceof HolderLookup.RegistryLookup.Delegate<Recipe<?>> delegate)
                recipeLookup = delegate.parent();

            for(Map.Entry<Identifier,RecipeBuilder> entry : PotteryRecipeGenerator.this.recipes.entrySet()){
                Identifier location = entry.getKey();
                this.advancement(location.getNamespace(), "recipes/" + location.getPath())
                    .parent(net.minecraft.data.recipes.RecipeBuilder.ROOT_RECIPE_ADVANCEMENT)
                    .criterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(
                        Holder.Reference.createStandAlone(
                            recipeLookup,
                            ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, location)
                        )
                    ))
                    .criterion("recipe_condition", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.DECORATED_POT_INGREDIENTS).build()))
                    .requirementGroup("has_the_recipe", "recipe_condition")
                    .icon(entry.getValue().output)
                    .dontShowToast()
                    .dontAnnounceToChat()
                    .rewardRecipe(location);
            }
        }
    }
}
