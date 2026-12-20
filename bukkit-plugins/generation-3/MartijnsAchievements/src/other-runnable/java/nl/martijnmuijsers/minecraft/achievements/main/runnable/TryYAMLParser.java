package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import java.io.FileInputStream;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TryYAMLParser {
	
	public static void main(String[] args) {
		System.out.println();
		System.out.println("---- 1:");
		try {
			Yaml yaml = new Yaml();
			Object obj = yaml.load(new FileInputStream("C:\\Users\\Martijn\\Desktop\\test yaml load.yml"));
			System.out.println(obj);
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println();
		System.out.println("---- 2:");
		try {
			LoaderOptions options = new LoaderOptions();
	        options.setMaxAliasesForCollections(1000);
			Yaml yaml = new Yaml(options);
			Object obj = yaml.load(new FileInputStream("C:\\Users\\Martijn\\Desktop\\test yaml load.yml"));
			System.out.println(obj);
		} catch (Exception e) {
			e.printStackTrace();
		}
		/*
		Composer composer = new Composer(
	            new ParserImpl(new InputStreamReader(new FileInputStream("C:\\Users\\Martijn\\Desktop\\test yaml load.yml"))),
	            new Resolver(),
	            loaderOptions);*/
		
	}
	
}
