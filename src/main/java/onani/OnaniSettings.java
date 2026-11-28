package onani;

import carpet.api.settings.Rule;
import carpet.api.settings.RuleCategory;

public class OnaniSettings {
    public static final String HIDE_ARMOR_RULE = "hideArmor";
    public static final String LEGIT_SPECTATOR_RULE = "legitspectatorcommand";

    @Rule(categories = {RuleCategory.FEATURE})
    public static boolean hideArmor = false;

    @Rule(categories = {RuleCategory.FEATURE})
    public static boolean legitspectatorcommand = false;
}
