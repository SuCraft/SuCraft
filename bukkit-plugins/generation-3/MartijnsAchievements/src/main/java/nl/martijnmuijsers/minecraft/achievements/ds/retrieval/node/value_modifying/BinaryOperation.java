package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.BinaryOperatorNode.BinaryOperatorNodeValueSide;
import nl.martijnmuijsers.util.math.LongOrDouble;

@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Getter
public enum BinaryOperation {
	
	GT("gt", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return false;
		}
		Optional<Long> lAsLong = getComparableLongRepresentation(l);
		Optional<Long> rAsLong = getComparableLongRepresentation(r);
		if (lAsLong.isPresent() && rAsLong.isPresent()) {
			return lAsLong.get().compareTo(rAsLong.get()) > 0;
		}
		Optional<Float> lAsFloat = getComparableFloatRepresentation(l);
		Optional<Float> rAsFloat = getComparableFloatRepresentation(r);
		if (lAsFloat.isPresent() && rAsFloat.isPresent()) {
			return lAsFloat.get().compareTo(rAsFloat.get()) > 0;
		}
		Optional<Double> lAsDouble = getComparableDoubleRepresentation(l);
		Optional<Double> rAsDouble = getComparableDoubleRepresentation(r);
		if (lAsDouble.isPresent() && rAsDouble.isPresent()) {
			return lAsDouble.get().compareTo(rAsDouble.get()) > 0;
		}
		throw new IllegalArgumentException("Tried to compare non-number values: " + l + " versus " + r);
	}, BinaryOperatorNodeValueSide.LEFT),
	EQ("eq", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return false;
		}
		Optional<Long> lAsLong = getComparableLongRepresentation(l);
		Optional<Long> rAsLong = getComparableLongRepresentation(r);
		if (lAsLong.isPresent() && rAsLong.isPresent()) {
			return lAsLong.get().equals(rAsLong.get());
		}
		Optional<Float> lAsFloat = getComparableFloatRepresentation(l);
		Optional<Float> rAsFloat = getComparableFloatRepresentation(r);
		if (lAsFloat.isPresent() && rAsFloat.isPresent()) {
			return lAsFloat.get().equals(rAsFloat.get());
		}
		Optional<Double> lAsDouble = getComparableDoubleRepresentation(l);
		Optional<Double> rAsDouble = getComparableDoubleRepresentation(r);
		if (lAsDouble.isPresent() && rAsDouble.isPresent()) {
			return lAsDouble.get().equals(rAsDouble.get());
		}
		Optional<Boolean> lAsBoolean = getComparableBooleanRepresentation(l);
		Optional<Boolean> rAsBoolean = getComparableBooleanRepresentation(r);
		if (lAsBoolean.isPresent() && rAsBoolean.isPresent()) {
			return lAsBoolean.get().equals(rAsBoolean.get());
		}
		Optional<String> lAsString = getComparableStringRepresentation(l);
		Optional<String> rAsString = getComparableStringRepresentation(r);
		if (lAsString.isPresent() && rAsString.isPresent()) {
			return lAsString.get().equals(rAsString.get());
		}
		return l.equals(r);
	}, BinaryOperatorNodeValueSide.LEFT),
	GEQ("geq", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return false;
		}
		return (boolean) EQ.apply(l, r) || (boolean) GT.apply(l, r);
	}, BinaryOperatorNodeValueSide.LEFT),
	LT("lt", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return false;
		}
		return GT.apply(r, l);
	}, BinaryOperatorNodeValueSide.LEFT),
	LEQ("leq", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return false;
		}
		return GEQ.apply(r, l);
	}, BinaryOperatorNodeValueSide.LEFT),
	NEQ("neq", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return false;
		}
		return !((boolean) EQ.apply(l, r));
	}, BinaryOperatorNodeValueSide.LEFT),
	MIN("min", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return null;
		}
		Optional<Long> lAsLong = getComparableLongRepresentation(l);
		Optional<Long> rAsLong = getComparableLongRepresentation(r);
		if (lAsLong.isPresent() && rAsLong.isPresent()) {
			return Math.min(lAsLong.get(), rAsLong.get());
		}
		Optional<Float> lAsFloat = getComparableFloatRepresentation(l);
		Optional<Float> rAsFloat = getComparableFloatRepresentation(r);
		if (lAsFloat.isPresent() && rAsFloat.isPresent()) {
			return Math.min(lAsFloat.get(), rAsFloat.get());
		}
		Optional<Double> lAsDouble = getComparableDoubleRepresentation(l);
		Optional<Double> rAsDouble = getComparableDoubleRepresentation(r);
		if (lAsDouble.isPresent() && rAsDouble.isPresent()) {
			return Math.min(lAsDouble.get(), rAsDouble.get());
		}
		throw new IllegalArgumentException("Tried to get minimum of non-number values: " + l + " versus " + r);
	}, BinaryOperatorNodeValueSide.NONE),
	MAX("max", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return null;
		}
		Optional<Long> lAsLong = getComparableLongRepresentation(l);
		Optional<Long> rAsLong = getComparableLongRepresentation(r);
		if (lAsLong.isPresent() && rAsLong.isPresent()) {
			return Math.max(lAsLong.get(), rAsLong.get());
		}
		Optional<Float> lAsFloat = getComparableFloatRepresentation(l);
		Optional<Float> rAsFloat = getComparableFloatRepresentation(r);
		if (lAsFloat.isPresent() && rAsFloat.isPresent()) {
			return Math.max(lAsFloat.get(), rAsFloat.get());
		}
		Optional<Double> lAsDouble = getComparableDoubleRepresentation(l);
		Optional<Double> rAsDouble = getComparableDoubleRepresentation(r);
		if (lAsDouble.isPresent() && rAsDouble.isPresent()) {
			return Math.max(lAsDouble.get(), rAsDouble.get());
		}
		throw new IllegalArgumentException("Tried to get minimum of non-number values: " + l + " versus " + r);
	}, BinaryOperatorNodeValueSide.NONE),
	SUBTRACT("subtract", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return null;
		}
		Optional<Long> lAsLong = getComparableLongRepresentation(l);
		Optional<Long> rAsLong = getComparableLongRepresentation(r);
		if (lAsLong.isPresent() && rAsLong.isPresent()) {
			return lAsLong.get() - rAsLong.get();
		}
		Optional<Float> lAsFloat = getComparableFloatRepresentation(l);
		Optional<Float> rAsFloat = getComparableFloatRepresentation(r);
		if (lAsFloat.isPresent() && rAsFloat.isPresent()) {
			return lAsFloat.get() - rAsFloat.get();
		}
		Optional<Double> lAsDouble = getComparableDoubleRepresentation(l);
		Optional<Double> rAsDouble = getComparableDoubleRepresentation(r);
		if (lAsDouble.isPresent() && rAsDouble.isPresent()) {
			return lAsDouble.get() - rAsDouble.get();
		}
		throw new IllegalArgumentException("Tried to apply subtraction to non-number values: " + l + " minus " + r);
	}, BinaryOperatorNodeValueSide.NONE),
	SALDO("saldo", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return null;
		}
		return MAX.apply(SUBTRACT.apply(l, r), 0);
	}, BinaryOperatorNodeValueSide.NONE),
	DISTANCE("distance", (l, r) -> {
		if (l == null || r == null || (l instanceof Optional<?> && ((Optional<?>) l).isEmpty()) || (r instanceof Optional<?> && ((Optional<?>) r).isEmpty())) {
			return null;
		}
		Object lTowardsLocation = moveTowardsLocationRepresentation(l);
		Object rTowardsLocation = moveTowardsLocationRepresentation(r);
		if ((lTowardsLocation == null || lTowardsLocation instanceof Location) && (rTowardsLocation == null || rTowardsLocation instanceof Location)) {
			if (lTowardsLocation == null || rTowardsLocation == null) {
				return null;
			}
			Location lAsLocation = (Location) lTowardsLocation;
			Location rAsLocation = (Location) rTowardsLocation;
			if (!lAsLocation.getWorld().equals(rAsLocation.getWorld())) {
				return null;
			}
			return lAsLocation.distance(rAsLocation);
		}
		throw new IllegalArgumentException("Tried to apply subtraction to non-location values: " + l + " minus " + r);
	}, BinaryOperatorNodeValueSide.NONE);
	
	String operatorString;
	BiFunction<Object, Object, Object> application;
	BinaryOperatorNodeValueSide defaultValueSide;
	
	public @Nullable Object apply(Object leftHandValue, Object rightHandValue) {
		return application.apply(leftHandValue, rightHandValue);
	}
	
	private static Optional<Long> getComparableLongRepresentation(Object obj) {
		if (obj instanceof Optional) {
			Optional<?> optionalObj = (Optional<?>) obj;
			if (optionalObj.isPresent()) {
				return getComparableLongRepresentation(optionalObj.get());
			}
			return Optional.empty();
		}
		if (obj instanceof Byte || obj instanceof Short || obj instanceof Integer || obj instanceof Long) {
			return Optional.of(((Number) obj).longValue());
		}
		if (obj instanceof LongOrDouble) {
			LongOrDouble longOrDouble = (LongOrDouble) obj;
			if (longOrDouble.isLong()) {
				return Optional.of(longOrDouble.longValue());
			}
		}
		return Optional.empty();
	}
	
	private static Optional<Float> getComparableFloatRepresentation(Object obj) {
		if (obj instanceof Optional) {
			Optional<?> optionalObj = (Optional<?>) obj;
			if (optionalObj.isPresent()) {
				return getComparableFloatRepresentation(optionalObj.get());
			}
			return Optional.empty();
		}
		if (obj instanceof Float || getComparableLongRepresentation(obj).isPresent()) {
			return Optional.of(((Number) obj).floatValue());
		}
		return Optional.empty();
	}
	
	private static Optional<Double> getComparableDoubleRepresentation(Object obj) {
		if (obj instanceof Optional) {
			Optional<?> optionalObj = (Optional<?>) obj;
			if (optionalObj.isPresent()) {
				return getComparableDoubleRepresentation(optionalObj.get());
			}
			return Optional.empty();
		}
		if (obj instanceof Double || getComparableFloatRepresentation(obj).isPresent()) {
			return Optional.of(((Number) obj).doubleValue());
		}
		if (obj instanceof LongOrDouble) {
			return Optional.of(((LongOrDouble) obj).value());
		}
		return Optional.empty();
	}
	
	private static Optional<Boolean> getComparableBooleanRepresentation(Object obj) {
		if (obj instanceof Optional) {
			Optional<?> optionalObj = (Optional<?>) obj;
			if (optionalObj.isPresent()) {
				return getComparableBooleanRepresentation(optionalObj.get());
			}
			return Optional.empty();
		}
		if (obj instanceof Boolean) {
			return Optional.of((Boolean) obj);
		}
		return Optional.empty();
	}
	
	private static Optional<String> getComparableStringRepresentation(Object obj) {
		if (obj instanceof Optional) {
			Optional<?> optionalObj = (Optional<?>) obj;
			if (optionalObj.isPresent()) {
				return getComparableStringRepresentation(optionalObj.get());
			}
			return Optional.empty();
		}
		if (obj instanceof String) {
			return Optional.of((String) obj);
		}
		if (obj instanceof Character) {
			return Optional.of(""+obj);
		}
		if (obj instanceof Enum<?>) {
			return Optional.of(((Enum<?>) obj).name());
		}
		if (obj instanceof NamespacedKey || obj instanceof UUID) {
			return Optional.of(obj.toString());
		}
		return Optional.empty();
	}
	
	private static @Nullable Object moveTowardsLocationRepresentation(@Nullable Object obj) {
		if (obj instanceof Optional) {
			Optional<?> optionalObj = (Optional<?>) obj;
			if (optionalObj.isPresent()) {
				return moveTowardsLocationRepresentation(optionalObj.get());
			}
			return Optional.empty();
		}
		if (obj instanceof Location) {
			return obj;
		}
		if (obj instanceof Entity) {
			return ((Entity) obj).getLocation();
		}
		if (obj instanceof Block) {
			return ((Block) obj).getLocation();
		}
		return obj;
	}
	
}
