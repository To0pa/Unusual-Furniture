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

import net.minecraft.resources.ResourceLocation;

import org.jspecify.annotations.Nullable;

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
		RegistryGroup<T> c = new RegistryGroup<>();
		children.add(c);
		return c;
	}

	public RegistryGroup<T> child(String key) {
		RegistryGroup<T> c = new RegistryGroup<>(key);
		children.add(c);
		return c;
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
		for (RegistryGroup<T> c : children) {
			c.forEachEntry(consumer);
		}
	}

	public LinkedHashMap<T, ResourceLocation> flatten() {
		LinkedHashMap<T, ResourceLocation> out = new LinkedHashMap<>();
		collect(out);
		return out;
	}

	private void collect(LinkedHashMap<T, ResourceLocation> out) {
		out.putAll(entries);
		for (RegistryGroup<T> c : children) {
			c.collect(out);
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
