package fr.gosim.bot.api.feature.document.adapter.out;

import fr.gosim.bot.api.feature.document.application.port.out.WebCrawlerPort;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

@Component
@Slf4j
public class WebCrawlerAdapter implements WebCrawlerPort {

    private static final int MAX_PAGES = 20;
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; ChatbotBot/1.0; +https://chatwise.io)";

    @Override
    public String crawl(String url) {
        Set<String> visited = new HashSet<>();
        StringBuilder allText = new StringBuilder();
        crawlRecursive(url, visited, allText);
        String result = allText.toString().strip();
        if (result.isEmpty()) {
            log.warn("Crawl returned no content for {}", url);
        }
        return result;
    }

    private void crawlRecursive(String url, Set<String> visited, StringBuilder allText) {
        if (visited.size() >= MAX_PAGES || visited.contains(url)) {
            return;
        }
        visited.add(url);
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .referrer("https://www.google.com")
                    .timeout(10_000)
                    .get();

            allText.append(doc.body().text()).append("\n\n");

            Elements links = doc.select("a[href]");
            for (Element link : links) {
                String absUrl = link.attr("abs:href");
                if (isSameDomain(url, absUrl) && !isAsset(absUrl)) {
                    crawlRecursive(absUrl, visited, allText);
                }
            }
            Thread.sleep(500);
        } catch (IOException | InterruptedException e) {
            log.warn("Failed to crawl {}: {}", url, e.getMessage());
        }
    }

    private boolean isSameDomain(String base, String target) {
        try {
            String baseHost = new java.net.URL(base).getHost();
            String targetHost = new java.net.URL(target).getHost();
            return baseHost.equals(targetHost);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAsset(String url) {
        String lower = url.toLowerCase();
        return lower.endsWith(".pdf") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".png") || lower.endsWith(".gif") || lower.endsWith(".zip")
                || lower.endsWith(".svg") || lower.endsWith(".ico");
    }
}
