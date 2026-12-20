package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SortAchievementsInConfiguration {
	
	static class ConfNode {
		
		List<String> lines;
		String name;
		
		boolean isTop() {
			return lines.size() <= 2 && lines.get(0).trim().length() >= 1 &&  lines.get(0).trim().charAt(0) == '#';
		}
		
		boolean isBad() {
			return !isTop() && name == null;
		}
		
	}
	
	@SuppressWarnings("resource")
	public static void main(String[] args) throws Exception {
		BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream("C:\\Users\\Martijn\\Desktop\\Martijn\\Minecraft\\testachs\\plugins\\MartijnsAchievements\\achievements.yml")));
		List<String> lines = new ArrayList<>();
		while (true) {
			String line = r.readLine();
			if (line == null) {
				break;
			}
			lines.add(line);
		}
		if (!lines.get(lines.size()-1).isBlank()) {
			throw new IllegalArgumentException("Last line of file must be blank");
		}
		List<ConfNode> all = new ArrayList<>();
		ConfNode current = new ConfNode();
		current.lines = new ArrayList<>();
		for (String line : lines) {
			if (line.isBlank()) {
				if (!current.lines.isEmpty()) {
					all.add(current);
				}
				current = new ConfNode();
				current.lines = new ArrayList<>();
			}
			current.lines.add(line);
			if (line.trim().startsWith("name:")) {
				current.name = line.substring(line.indexOf(':')+1).trim();
			}
		}
		Collections.sort(all, (c1, c2) -> {
			if (c1.isTop()) {
				if (c2.isTop()) {
					return 0;
				}
				return -1;
			}
			if (c2.isTop()) {
				return 1;
			}
			if (c1.isBad()) {
				if (c2.isBad()) {
					return 0;
				}
				return 1;
			}
			if (c2.isBad()) {
				return -1;
			}
			return c1.name.compareTo(c2.name);
		});
		for (ConfNode c : all) {
			for (String line : c.lines) {
				System.out.println(line);
			}
			System.out.println();
		}
	}
	
}
