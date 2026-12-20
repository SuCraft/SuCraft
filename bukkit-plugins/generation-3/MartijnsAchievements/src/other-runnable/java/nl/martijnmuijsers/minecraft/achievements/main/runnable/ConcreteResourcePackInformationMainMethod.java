package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import java.util.Map;

public class ConcreteResourcePackInformationMainMethod {

    public static void main(String[] args) {
        // Make sure RunnableMainCreateResourcePackImages.customModelDataPerDescriptor is initialized
        RunnableMainCreateResourcePackImages.getCustomModelDataForDescriptor("");
        // Print the code for initializing customModelDataPerDescriptor
        for (Map.Entry<String, Integer> entry : RunnableMainCreateResourcePackImages.customModelDataPerDescriptor.entrySet()) {
            System.out.println("customModelDataPerDescriptor.put(\"" + entry.getKey() + "\", " + entry.getValue() + ");");
        }
    }

}
