package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import java.io.FileInputStream;
import java.io.FileNotFoundException;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLParser;

@UtilityClass
public class TryOwnYAMLParser {
	
	public static void main(String[] args) throws FileNotFoundException {
		YAMLNode yamlNode = YAMLParser.parse(new FileInputStream("C:\\Users\\Martijn\\Desktop\\test yaml load.yml"));
		System.out.println(yamlNode);
	}
	
}
