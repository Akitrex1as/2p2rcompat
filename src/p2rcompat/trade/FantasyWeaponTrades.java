package p2rcompat.trade;

import net.minecraftforge.fml.common.registry.VillagerRegistry;

/** Adds FantasyWeaponTrade to the weapon smith's third level. */
public final class FantasyWeaponTrades {

    private FantasyWeaponTrades() {
    }

    public static void register() {
        // Profession 3 is the blacksmith; its second career is the weapon smith
        VillagerRegistry.VillagerCareer career = VillagerRegistry.getById(3).getCareer(1);
        if ("weapon".equals(career.getName())) {
            career.addTrade(3, new FantasyWeaponTrade());
        } else {
            System.out.println("[2P2Rcompat] Weapon smith career not found, got " + career.getName());
        }
    }
}
