package net.toopa.unusual_furniture.common.network;

import net.toopa.unusual_furniture.CommonAbstraction;

public final class UFNetworking {

	private UFNetworking() {
	}

	public static void init() {
		CommonAbstraction.INSTANCE.registerServerboundPayload(PlacingScrollPayload.TYPE, PlacingScrollPayload.STREAM_CODEC, PlacingScrollPayload::handle);
		CommonAbstraction.INSTANCE.registerClientboundPayload(FrostSyncPayload.TYPE, FrostSyncPayload.STREAM_CODEC);
		CommonAbstraction.INSTANCE.registerClientboundPayload(TableclothSyncPayload.TYPE, TableclothSyncPayload.STREAM_CODEC);
	}
}
