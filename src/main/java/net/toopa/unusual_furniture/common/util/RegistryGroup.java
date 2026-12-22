package net.toopa.unusual_furniture.common.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.ResourceLocation;

public class RegistryGroup<T> implements Iterable<Map.Entry<T, ResourceLocation>> {

	private final LinkedHashMap<T, ResourceLocation> entries = new LinkedHashMap<>();
	private final List<RegistryGroup<T>> children = new ArrayList<>();
	private final @Nullable String key;

	public RegistryGroup() {
		this(null);
	}

	private RegistryGroup(@Nullable String key) {
		this.key = key;
	}

	public RegistryGroup<T> child() {
		RegistryGroup<T> child = new RegistryGroup<>();
		children.add(child);
		return child;
	}

	public RegistryGroup<T> child(String key) {
		RegistryGroup<T> child = new RegistryGroup<>(key);
		children.add(child);
		return child;
	}

	/**
	 * Optional identifier of this group, used e.g. for creative tab group names.
	 */
	public Optional<String> key() {
		return Optional.ofNullable(key);
	}

	public RegistryGroup<T> add(T obj, ResourceLocation id) {
		entries.put(obj, id);
		return this;
	}

	public LinkedHashMap<T, ResourceLocation> entries() {
		return entries;
	}

	public List<RegistryGroup<T>> children() {
		return children;
	}

	public void forEachEntry(BiConsumer<T, ResourceLocation> consumer) {
		entries.forEach(consumer);
		for (RegistryGroup<T> child : children) {
			child.forEachEntry(consumer);
		}
	}

	/** First entry in this group or its children without allocating a flattened copy. */
	public Optional<T> firstEntry() {
		if (!entries.isEmpty()) {
			return Optional.of(entries.keySet().iterator().next());
		}
		for (RegistryGroup<T> child : children) {
			Optional<T> found = child.firstEntry();
			if (found.isPresent()) {
				return found;
			}
		}
		return Optional.empty();
	}

	public LinkedHashMap<T, ResourceLocation> flatten() {
		LinkedHashMap<T, ResourceLocation> out = new LinkedHashMap<>();
		collect(out);
		return out;
	}

	private void collect(LinkedHashMap<T, ResourceLocation> out) {
		out.putAll(entries);
		for (RegistryGroup<T> child : children) {
			child.collect(out);
		}
	}

	public Stream<Map.Entry<T, ResourceLocation>> stream() {
		return StreamSupport.stream(spliterator(), false);
	}

	/**
	 * Extracts all keys (T) as an array. Pass a generator like `Block[]::new` or `Item[]::new`.
	 */
	public T[] keys(IntFunction<T[]> generator) {
		return flatten().keySet().toArray(generator);
	}

	public ResourceLocation[] values() {
		return flatten().values().toArray(new ResourceLocation[0]);
	}

	@Override
	public Iterator<Map.Entry<T, ResourceLocation>> iterator() {
		return flatten().entrySet().iterator();
	}
}
