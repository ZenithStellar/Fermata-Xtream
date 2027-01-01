package me.aap.fermatamodfs.auto.dear.google.why.bingo2.fs.engine.exoplayer;

import android.util.Base64;

import androidx.annotation.NonNull;
import androidx.media3.exoplayer.drm.ExoMediaDrm;
import androidx.media3.exoplayer.drm.MediaDrmCallback;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import me.aap.fermatamodfs.auto.dear.google.why.bingo2.fs.media.lib.ClearKey;
import me.aap.utils.log.Log;

/**
 * ClearKey "license server" without any network: the FrameworkMediaDrm
 * CLEARKEY CDM issues key-request JSON; we answer with the KID:KEY pair
 * taken from the M3U playlist in W3C clearkey license format.
 *
 * Port of the working Fermata2.0 {@code IptvClearKeyCallback} (v88b/v128)
 * to Java. The base64 encoding MUST be URL-safe WITHOUT padding — the AOSP
 * ClearKey CDM parses the license with JsonWebKey::decodeBase64String which
 * rejects any string containing '=' ("EME forbids padding") and then re-pads
 * it itself. With padding kept, every key is silently dropped and playback
 * dies with ERROR_DRM_NO_LICENSE.
 */
public final class ClearKeyDrmCallback implements MediaDrmCallback {

	private final String kidHex;
	private final String cekHex;

	public ClearKeyDrmCallback(String kidHex, String cekHex) {
		this.kidHex = kidHex.toLowerCase();
		this.cekHex = cekHex.toLowerCase();
	}

	@NonNull
	@Override
	public MediaDrmCallback.Response executeProvisionRequest(@NonNull UUID uuid,
																									 @NonNull ExoMediaDrm.ProvisionRequest request) {
		throw new UnsupportedOperationException("clearkey needs no provisioning");
	}

	@NonNull
	@Override
	public MediaDrmCallback.Response executeKeyRequest(@NonNull UUID uuid,
																						 @NonNull ExoMediaDrm.KeyRequest request) {
		byte[] kid = ClearKey.hexToBytes(kidHex);
		byte[] cek = ClearKey.hexToBytes(cekHex);
		String json = "{\"keys\":[{\"kty\":\"oct\",\"k\":\"" +
				toB64Url(cek) + "\",\"kid\":\"" + toB64Url(kid) +
				"\"}],\"type\":\"temporary\"}";
		Log.d("ClearKeyDrmCallback: answering key request for kid=", kidHex);
		return new MediaDrmCallback.Response(json.getBytes(StandardCharsets.UTF_8));
	}

	private static String toB64Url(byte[] bytes) {
		return Base64.encodeToString(bytes,
				Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
	}
}
