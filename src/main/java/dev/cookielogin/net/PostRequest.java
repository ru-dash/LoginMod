package dev.cookielogin.net;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringJoiner;

/**
 * Minimal HTTP POST wrapper. Adapted from the reference
 * Account-Switcher-with-Cookies project.
 */
public final class PostRequest {
    public final HttpURLConnection conn;

    public PostRequest(String uri) throws Exception {
        this.conn = (HttpURLConnection) new URL(uri).openConnection();
        this.conn.setRequestMethod("POST");
        this.conn.setDoOutput(true);
        this.conn.setDoInput(true);
        this.conn.setConnectTimeout(15000);
        this.conn.setReadTimeout(20000);
    }

    public PostRequest header(String key, String value) {
        this.conn.setRequestProperty(key, value);
        return this;
    }

    public void post(String s) throws IOException {
        byte[] out = s.getBytes(StandardCharsets.UTF_8);
        this.conn.connect();
        try (OutputStream os = this.conn.getOutputStream()) {
            os.write(out);
            os.flush();
        }
    }

    public void post(Map<Object, Object> map) throws Exception {
        StringJoiner sj = new StringJoiner("&");
        for (Entry<Object, Object> entry : map.entrySet()) {
            sj.add(URLEncoder.encode(entry.getKey().toString(), "UTF-8")
                    + "=" + URLEncoder.encode(entry.getValue().toString(), "UTF-8"));
        }
        post(sj.toString());
    }

    public int response() throws IOException {
        return this.conn.getResponseCode();
    }

    public String body() throws IOException {
        StringBuilder sb = new StringBuilder();
        try (Reader r = new InputStreamReader(this.conn.getInputStream(), StandardCharsets.UTF_8)) {
            int i;
            while ((i = r.read()) >= 0) {
                sb.append((char) i);
            }
        }
        return sb.toString();
    }
}
