package spout.util.mojang.codec;

import java.lang.reflect.Modifier;
import java.util.Arrays;

public interface StaticFieldViaIdentifierCodec {

    static <T> java.util.stream.Stream<it.unimi.dsi.fastutil.Pair<String, T>> getStaticFieldValues(Class<T> typeClass) {
        return Arrays.stream(typeClass.getDeclaredFields())
            .filter(field -> Modifier.isPublic(field.getModifiers()) && Modifier.isStatic(field.getModifiers()) && Modifier.isFinal(field.getModifiers()))
            .filter(field -> typeClass.isAssignableFrom(field.getType()))
            .map(field -> {
                try {
                    field.trySetAccessible();
                    return it.unimi.dsi.fastutil.Pair.of(field.getName(), (T) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            });
    }

}
