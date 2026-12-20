package nl.martijnmuijsers.minecraft.votes.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsVotesPermission implements TypicalPermission {
	
	VOTE_COMMAND("martijnsvotes.vote");
	
	@Getter
	private final String name;
	
}
