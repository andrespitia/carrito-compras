package es.ugr.tienda.controller;

import es.ugr.tienda.news.NewsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class HomeController {

    private final NewsService newsService;

    public HomeController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("news", newsService.getLatestNews());
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
