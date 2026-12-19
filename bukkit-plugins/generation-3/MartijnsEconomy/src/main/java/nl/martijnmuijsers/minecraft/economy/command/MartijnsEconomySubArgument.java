package nl.martijnmuijsers.minecraft.economy.command;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;

@UtilityClass
public class MartijnsEconomySubArgument {
	
	public final SubArgument
	MONEY_ADD = new SubArgument("add", "grant"),
	MONEY_SUBTRACT = new SubArgument("subtract", "strip", "deduct"),
	MONEY_SET = new SubArgument("set"),
	MONEY_PAY = new SubArgument("pay"),
	MONEY_SEE = new SubArgument("see", "check"),
	MONEY_HELP = new SubArgument("help", "?", "info");
	
	public final SubArgument[] MONEY = {
			MONEY_ADD,
			MONEY_SUBTRACT,
			MONEY_SET,
			MONEY_PAY
	};
	
}
