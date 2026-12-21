package net.toopa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import java.util.function.BiConsumer;
import java.util.function.Function;

// Backport of the 1.20.5 stream codec, with only what the payloads use.
public interface StreamCodec<B, V> {

	V decode(B buf);

	void encode(B buf, V value);

	static <B, V> StreamCodec<B, V> of(BiConsumer<B, V> encoder, Function<B, V> decoder) {
		return new StreamCodec<>() {
			@Override
			public V decode(B buf) {
				return decoder.apply(buf);
			}

			@Override
			public void encode(B buf, V value) {
				encoder.accept(buf, value);
			}
		};
	}

	default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
		StreamCodec<B, V> self = this;
		return of((buf, value) -> self.encode(buf, from.apply(value)), buf -> to.apply(self.decode(buf)));
	}

	@SuppressWarnings("unchecked")
	default <S extends B> StreamCodec<S, V> cast() {
		return (StreamCodec<S, V>) this;
	}
}
*///?}
