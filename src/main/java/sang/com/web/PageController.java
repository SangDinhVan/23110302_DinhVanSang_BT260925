package sang.com.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class PageController {
    @GetMapping("/")
    public String home(){ return "index"; }


    @GetMapping("/products-by-price")
    public String productsByPrice(){ return "products-by-price"; }


    @GetMapping("/products-by-category")
    public String productsByCategory(){ return "products-by-category"; }


    @GetMapping("/crud-examples")
    public String crudExamples(){ return "crud-examples"; }
}