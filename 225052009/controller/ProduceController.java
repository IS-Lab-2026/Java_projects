
package sarurasoko.controller;

import sarurasoko.entity.Produce;
import sarurasoko.repository.ProduceRepository;
import sarurasoko.service.ProduceService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ProduceController {

    private final ProduceService produceService;
    private final ProduceRepository produceRepository;

    public ProduceController(
            ProduceService produceService,
            ProduceRepository produceRepository) {

        this.produceService = produceService;
        this.produceRepository = produceRepository;
    }

    @GetMapping("/farmer/produce")
    public String showProducePage(
            Authentication authentication,
            Model model) {

        model.addAttribute("produce", new Produce());

        model.addAttribute(
                "produceList",
                produceRepository.findByFarmer_Email(
                        authentication.getName()
                )
        );

        return "farmer/produce";
    }

    // FARMER: View expected harvest listings.
    @GetMapping("/farmer/expected-harvests")
    public String showExpectedHarvests(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "expectedHarvests",
                produceRepository
                        .findByFarmer_EmailAndListingTypeOrderByHarvestDateAsc(
                                authentication.getName(),
                                Produce.ListingType.EXPECTED_HARVEST
                        )
        );

        return "farmer/expected-harvests";
    }

    @PostMapping("/farmer/produce")
    public String addProduce(
            @ModelAttribute("produce") Produce produce,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            produceService.addProduce(
                    produce,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your product has been published successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/produce";
    }

    @GetMapping("/farmer/produce/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        return produceRepository
                .findByIdAndFarmer_Email(
                        id,
                        authentication.getName()
                )
                .map(produce -> {
                    model.addAttribute("produce", produce);
                    return "farmer/edit-produce";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "error",
                            "Product not found or access denied."
                    );

                    return "redirect:/farmer/produce";
                });
    }

    @PostMapping("/farmer/produce/edit/{id}")
    public String updateProduce(
            @PathVariable Long id,
            @ModelAttribute("produce") Produce produce,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            produceService.updateProduce(
                    id,
                    produce,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Product updated successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/produce";
    }

    @PostMapping("/farmer/produce/delete/{id}")
    public String deleteProduce(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            produceService.deleteProduce(
                    id,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Product deleted successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/produce";
    }
}
