package com.dynamiterod.mod.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DynamiteRodItem extends FishingRodItem {

    // Количество динамита в круге
    private static final int TNT_COUNT = 24;
    // Радиус круга (в блоках)
    private static final double CIRCLE_RADIUS = 8.0;
    // Высота появления динамита над игроком
    private static final double SPAWN_HEIGHT = 50.0;
    // Задержка взрыва (в тиках, 1 тик = 0.05 сек)
    private static final int FUSE_TICKS = 60;

    public DynamiteRodItem() {
        super(new Properties()
                .stacksTo(1)
                .durability(0)
                .fireResistant());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) level;

            BlockPos playerPos = player.blockPosition();
            double centerX = playerPos.getX() + 0.5;
            double centerZ = playerPos.getZ() + 0.5;
            double spawnY = playerPos.getY() + SPAWN_HEIGHT;

            // Спавним TNT по кругу
            for (int i = 0; i < TNT_COUNT; i++) {
                double angle = (2 * Math.PI / TNT_COUNT) * i;
                double x = centerX + CIRCLE_RADIUS * Math.cos(angle);
                double z = centerZ + CIRCLE_RADIUS * Math.sin(angle);

                spawnTnt(serverLevel, player, x, spawnY, z);
            }

            // Дополнительный TNT в центре
            spawnTnt(serverLevel, player, centerX, spawnY, centerZ);

            // Звук
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 1.0f, 0.8f);

            player.swing(hand);

            player.sendSystemMessage(Component.literal(
                    "§c☠ §6Круг динамита вызван! §c☠"
            ));
        }

        // Удочка не использует заброс, возвращаем успех без изменений
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    private void spawnTnt(ServerLevel level, Player placer, double x, double y, double z) {
        PrimedTnt tnt = new PrimedTnt(level, x, y, z, placer);
        tnt.setFuse(FUSE_TICKS);
        level.addFreshEntity(tnt);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Правый клик — вызвать дождь динамита"));
        tooltip.add(Component.literal("§c⚠ §4Только через /give или читы"));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Эффект зачарования для крутого вида
        return true;
    }
}
