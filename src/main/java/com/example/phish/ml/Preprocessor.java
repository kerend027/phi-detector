package com.example.phish.ml;

import org.jsoup.Jsoup;

import java.net.URI;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Preprocessor {
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s\"'>]+", Pattern.CASE_INSENSITIVE);
    private static final Set<String> SUSPICIOUS_TLDS = new HashSet<>(Arrays.asList(
            "xyz","top","club","gq","work","icu","win","click"));

    public static String htmlToText(String htmlOrText) {
        if (htmlOrText == null) return "";
        return Jsoup.parse(htmlOrText).text();
    }

    public static List<String> extractUrls(String text) {
        List<String> urls = new ArrayList<>();
        if (text == null) return urls;
        Matcher m = URL_PATTERN.matcher(text);
        while (m.find()) urls.add(m.group());
        return urls;
    }

    public static Map<String, Double> urlFeatures(String text) {
        List<String> urls = extractUrls(text);
        int num = urls.size();
        boolean hasIp = false;
        boolean suspiciousTld = false;
        for (String u : urls) {
            try {
                String host = new URI(u).getHost();
                if (host == null) continue;
                if (host.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) hasIp = true;
                String[] parts = host.split("\\.");
                String tld = parts[parts.length - 1].toLowerCase();
                if (SUSPICIOUS_TLDS.contains(tld)) suspiciousTld = true;
            } catch (Exception ignored) { }
        }
        Map<String, Double> m = new HashMap<>();
        m.put("num_urls", (double) num);
        m.put("has_ip", hasIp ? 1.0 : 0.0);
        m.put("has_suspicious_tld", suspiciousTld ? 1.0 : 0.0);
        return m;
    }
}
