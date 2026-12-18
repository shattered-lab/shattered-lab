package com.shatteredpixel.shatteredpixeldungeon.android;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Base64;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.security.SecureRandom;
import static java.nio.charset.StandardCharsets.UTF_8;

final class FeedbackClient {
	private static final String DB = "https://shattered-lab-default-rtdb.europe-west1.firebasedatabase.app/feedback/";

	static JSONObject payload(String key, String category, String text, int rating, int build) throws Exception {
		JSONObject timestamp = new JSONObject().put(".sv", "timestamp");
		JSONObject item = new JSONObject().put("category", category).put("text", text)
				.put("build", build).put("createdAt", timestamp);
		if (rating > 0) item.put("rating", rating);
		return new JSONObject().put("lastAt", timestamp).put("lastId", key).put("items/"+key, item);
	}

	static synchronized String send(Context ctx, String category, String text, int rating, int build) {
		try {
			String api = ctx.getString(ctx.getResources().getIdentifier("google_api_key", "string", ctx.getPackageName()));
			AtomicFile file = new AtomicFile(new File(ctx.getNoBackupFilesDir(), "feedback.session"));
			String refresh = null;
			try {
				refresh = new String(file.readFully(), UTF_8);
			} catch (FileNotFoundException missing) {}
			JSONObject auth = null;
			if (refresh != null) {
				auth = post("https://securetoken.googleapis.com/v1/token?key="+api,
						"grant_type=refresh_token&refresh_token="+URLEncoder.encode(refresh,"UTF-8"), true, false);
				if (auth.has("error")) {
					String code = auth.getJSONObject("error").getString("message");
					if (!code.matches("USER_NOT_FOUND|TOKEN_EXPIRED|INVALID_REFRESH_TOKEN")) return "failed";
					auth = null;
				}
			}
			boolean signup = auth == null;
			if (signup) auth = post("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key="+api,
					"{\"returnSecureToken\":true}", false, false);
			String uid = auth.getString(signup ? "localId" : "user_id");
			String token = auth.getString(signup ? "idToken" : "id_token");
			String next = auth.getString(signup ? "refreshToken" : "refresh_token");
			if (!next.equals(refresh)) {
				FileOutputStream out = file.startWrite();
				try {
					out.write(next.getBytes(UTF_8));
					file.finishWrite(out);
				} catch (IOException e) {
					file.failWrite(out);
					throw e;
				}
			}
			byte[] random = new byte[15];
			new SecureRandom().nextBytes(random);
			String key = Base64.encodeToString(random, Base64.NO_WRAP | Base64.URL_SAFE);
			JSONObject body = payload(key, category, text, rating, build);
			JSONObject response = post(DB+uid+".json?auth="+URLEncoder.encode(token,"UTF-8")+"&print=silent",
					body.toString(), false, true);
			return response == null ? "success" : "wait";
		} catch (Exception e) {
			return "failed";
		}
	}

	private static JSONObject post(String url, String data, boolean form, boolean patch) throws Exception {
		HttpURLConnection connection = (HttpURLConnection)new URL(url).openConnection();
		try {
			connection.setInstanceFollowRedirects(false);
			connection.setConnectTimeout(8000);
			connection.setReadTimeout(10000);
			connection.setRequestMethod("POST");
			connection.setDoOutput(true);
			connection.setRequestProperty("Content-Type", form ? "application/x-www-form-urlencoded" : "application/json");
			if (patch) connection.setRequestProperty("X-HTTP-Method-Override", "PATCH");
			byte[] bytes = data.getBytes(UTF_8);
			try (OutputStream out = connection.getOutputStream()) {
				out.write(bytes);
			}
			int status = connection.getResponseCode();
			if (patch && (status == 204 || status == 200)) return null;
			if (status != 200 && status != (patch ? 401 : 400)) throw new IOException();
			try (InputStream in = status == 200 ? connection.getInputStream() : connection.getErrorStream()) {
				ByteArrayOutputStream buf = new ByteArrayOutputStream();
				byte[] chunk = new byte[2048];
				int n;
				while ((n = in.read(chunk)) != -1) buf.write(chunk, 0, n);
				JSONObject json = new JSONObject(buf.toString("UTF-8"));
				if (patch && !"Permission denied".equalsIgnoreCase(json.optString("error"))) throw new IOException();
				return json;
			}
		} finally {
			connection.disconnect();
		}
	}
}
