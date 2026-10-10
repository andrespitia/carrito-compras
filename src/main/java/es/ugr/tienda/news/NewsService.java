package es.ugr.tienda.news;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class NewsService {

    private static final Logger log = LoggerFactory.getLogger(NewsService.class);
    private static final Duration CACHE_TTL = Duration.ofMinutes(15);
    private static final int MAX_ARTICLES = 5;

    private static final List<NewsArticle> SAMPLE_NEWS = List.of(
        
        new NewsArticle("Spring Boot",
            "Documentación oficial del framework con el que está construida esta aplicación.",
            "https://docs.spring.io/spring-boot/"),
        new NewsArticle("Postman",
            "Programa para hacer solicitudes HTTP y HTTPS, permite la interacion con servidores.",
            "https://www.postman.com/"),
        new NewsArticle("Base de datos H2",
            "Base de datos en memoria donde se guardan los productos y los usuarios.",
            "https://h2database.com/html/main.html")
    );

    private final RestClient restClient;
    private final String apiUrl;
    private final String apiKey;
    private final String query;

    private List<NewsArticle> cache;
    private Instant cacheTime = Instant.EPOCH;

    public NewsService(RestClient.Builder builder,
                       @Value("${news.api.url}") String apiUrl,
                       @Value("${news.api.key:}") String apiKey,
                       @Value("${news.api.query:tecnología}") String query) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        this.restClient = builder.requestFactory(factory).build();
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.query = query;
    }

    public synchronized List<NewsArticle> getLatestNews() {
        if (apiKey == null || apiKey.isBlank()) {
            return SAMPLE_NEWS;
        }
        if (cache != null && Instant.now().isBefore(cacheTime.plus(CACHE_TTL))) {
            return cache;
        }
        try {
            NewsResponse response = restClient.get()
                    .uri(apiUrl + "?q={q}&language=es&sortBy=publishedAt&pageSize=20&apiKey={key}", query, apiKey)
                    .header("User-Agent", "carrito-compra-ugr")
                    .retrieve()
                    .body(NewsResponse.class);

            List<NewsArticle> articles = response == null || response.articles() == null ? List.of()
                    : response.articles().stream()
                        .filter(Objects::nonNull)
                        .filter(a -> a.title() != null && a.url() != null && !a.title().contains("[Removed]"))
                        .limit(MAX_ARTICLES)
                        .toList();

            if (articles.isEmpty()) {
                return SAMPLE_NEWS;
            }
            cache = articles;
            cacheTime = Instant.now();
            return cache;
        } catch (RestClientException e) {
            log.warn("No se pudieron obtener noticias de NewsAPI: {}", e.getMessage());
            return SAMPLE_NEWS;
        }
    }

    
    public record NewsResponse(String status, List<NewsArticle> articles) {
    }
}
