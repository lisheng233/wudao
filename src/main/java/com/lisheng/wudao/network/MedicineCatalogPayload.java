package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.medicine.MedicineRecipe;
import com.lisheng.wudao.medicine.MedicineRecipeClient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record MedicineCatalogPayload(List<MedicineRecipe> recipes) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MedicineCatalogPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("medicine_catalog"));

    public static final StreamCodec<FriendlyByteBuf, MedicineCatalogPayload> STREAM_CODEC =
            StreamCodec.of(MedicineCatalogPayload::encode, MedicineCatalogPayload::decode);

    public MedicineCatalogPayload {
        recipes = List.copyOf(recipes);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MedicineCatalogPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> MedicineRecipeClient.setAll(payload.recipes()));
    }

    private static void encode(FriendlyByteBuf buf, MedicineCatalogPayload payload) {
        buf.writeVarInt(payload.recipes.size());
        for (MedicineRecipe recipe : payload.recipes) {
            buf.writeUtf(recipe.id().toString());
            buf.writeUtf(BuiltInRegistries.ITEM.getKey(recipe.output()).toString());
            buf.writeVarInt(recipe.outputCount());
            buf.writeVarInt(recipe.ingredients().size());
            for (MedicineRecipe.Ingredient ingredient : recipe.ingredients()) {
                buf.writeUtf(ingredient.herb().id());
                buf.writeVarInt(ingredient.minYears());
            }
            buf.writeVarInt(recipe.time());
            buf.writeDouble(recipe.failureChance());
            buf.writeVarInt(recipe.qualityThresholds().size());
            for (double threshold : recipe.qualityThresholds()) {
                buf.writeDouble(threshold);
            }
        }
    }

    private static MedicineCatalogPayload decode(FriendlyByteBuf buf) {
        int count = readSize(buf, 256);
        List<MedicineRecipe> recipes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ResourceLocation id = ResourceLocation.tryParse(buf.readUtf(128));
            ResourceLocation outputId = ResourceLocation.tryParse(buf.readUtf(128));
            if (id == null || outputId == null) {
                throw new IllegalArgumentException("Invalid medicine recipe id");
            }
            Item output = BuiltInRegistries.ITEM.getOptional(outputId)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown medicine output " + outputId));
            int outputCount = buf.readVarInt();
            int ingredientCount = readSize(buf, 8);
            List<MedicineRecipe.Ingredient> ingredients = new ArrayList<>(ingredientCount);
            for (int j = 0; j < ingredientCount; j++) {
                String herbId = buf.readUtf(32);
                HerbSpecies herb = HerbSpecies.byId(herbId);
                if (herb == null) {
                    throw new IllegalArgumentException("Unknown herb " + herbId);
                }
                ingredients.add(new MedicineRecipe.Ingredient(herb, buf.readVarInt()));
            }
            int time = buf.readVarInt();
            double failureChance = buf.readDouble();
            int thresholdCount = readSize(buf, 8);
            List<Double> thresholds = new ArrayList<>(thresholdCount);
            for (int j = 0; j < thresholdCount; j++) {
                thresholds.add(buf.readDouble());
            }
            recipes.add(new MedicineRecipe(id, output, outputCount, ingredients, time,
                    failureChance, thresholds));
        }
        return new MedicineCatalogPayload(recipes);
    }

    private static int readSize(FriendlyByteBuf buf, int max) {
        int size = buf.readVarInt();
        if (size < 0 || size > max) {
            throw new IllegalArgumentException("Invalid collection size " + size);
        }
        return size;
    }
}