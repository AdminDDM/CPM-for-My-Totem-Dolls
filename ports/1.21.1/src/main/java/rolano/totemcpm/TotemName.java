package rolano.totemcpm;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.lopymine.mtd.extension.ItemStackExtension;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public record TotemName(String nick, boolean seated) {
    private static final Pattern TAG = Pattern.compile("^([A-Za-z0-9_]{1,16})\\s*\\|\\s*cpm(?:(2)|\\s*\\|\\s*(k))?$", 2);

    public static TotemName parse(String string) {
        if (string == null) {
            return null;
        }
        Matcher matcher = TAG.matcher(string.strip());
        return matcher.matches() ? new TotemName(matcher.group(1), matcher.group(2) != null || matcher.group(3) != null) : null;
    }

    public static TotemName parse(ItemStack itemStack) {
        if (!itemStack.is(Items.TOTEM_OF_UNDYING)) {
            return null;
        }
        Component component = ItemStackExtension.getRealCustomName(itemStack);
        return component == null ? null : TotemName.parse(component.getString());
    }
}

