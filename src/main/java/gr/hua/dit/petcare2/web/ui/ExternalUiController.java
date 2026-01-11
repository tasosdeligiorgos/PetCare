package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.service.ExternalInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui/external")
public class ExternalUiController {

    private final ExternalInfoService externalInfoService;

    public ExternalUiController(ExternalInfoService externalInfoService) {
        this.externalInfoService = externalInfoService;
    }

    @GetMapping("/catfact")
    public String catFactPage(Model model) {
        model.addAttribute("fact", externalInfoService.getRandomCatFact());
        return "external-catfact";
    }
}

