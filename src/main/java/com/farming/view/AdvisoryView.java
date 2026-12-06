package com.farming.view;

import com.farming.component.AdvisoryDetailCard;
import com.farming.component.MainAppLayout;
import com.farming.component.PageHeader;
import com.farming.component.SafetyWarningBanner;
import com.farming.entity.Crop;
import com.farming.entity.Pest;
import com.farming.entity.PesticideAdvisory;
import com.farming.entity.UserAccount;
import com.farming.security.SecurityService;
import com.farming.service.ActivityService;
import com.farming.service.AdvisoryService;
import com.farming.service.CropService;
import com.farming.service.PestService;
import com.farming.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;
import java.util.Optional;

/**
 * Page 7: Core Pesticide Usage Advisory search interface with crop-pest cascading selection,
 * mandatory safety compliance warning, and bookmarking support.
 */
@Route(value = "advisory", layout = MainAppLayout.class)
@PageTitle("Pesticide Usage Advisory | FarmCare")
@AnonymousAllowed
public class AdvisoryView extends VerticalLayout {

    private final CropService cropService;
    private final PestService pestService;
    private final AdvisoryService advisoryService;
    private final UserService userService;
    private final SecurityService securityService;
    private final ActivityService activityService;

    private final ComboBox<Crop> cropCombo = new ComboBox<>("Select Crop");
    private final ComboBox<Pest> pestCombo = new ComboBox<>("Select Pest");
    private final VerticalLayout resultsContainer = new VerticalLayout();

    public AdvisoryView(CropService cropService,
                        PestService pestService,
                        AdvisoryService advisoryService,
                        UserService userService,
                        SecurityService securityService,
                        ActivityService activityService) {
        this.cropService = cropService;
        this.pestService = pestService;
        this.advisoryService = advisoryService;
        this.userService = userService;
        this.securityService = securityService;
        this.activityService = activityService;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "SAFETY & LABEL COMPLIANCE",
                "Pesticide Usage Advisory",
                "Select a crop and target pest to inspect label compliance instructions, protective equipment, " +
                "storage/disposal guidance, and waiting periods. Demonstration records are clearly marked."
        );

        SafetyWarningBanner warningBanner = new SafetyWarningBanner();
        warningBanner.getStyle().set("margin-top", "1.25rem");

        Div searchCard = buildSearchCard();

        resultsContainer.setPadding(false);
        resultsContainer.setSpacing(true);
        resultsContainer.setWidthFull();
        resultsContainer.getStyle().set("margin-top", "1.5rem");

        container.add(header, warningBanner, searchCard, resultsContainer);
        add(container);

        renderResults(advisoryService.findAll());
    }

    private Div buildSearchCard() {
        Div card = new Div();
        card.addClassName("fc-card");
        card.getStyle().set("margin-top", "1.25rem");

        cropCombo.setItems(cropService.findAll());
        cropCombo.setItemLabelGenerator(Crop::getName);
        cropCombo.setPlaceholder("Choose a crop...");
        cropCombo.setClearButtonVisible(true);
        cropCombo.setWidth("260px");

        pestCombo.setItems(pestService.findAll());
        pestCombo.setItemLabelGenerator(Pest::getName);
        pestCombo.setPlaceholder("Choose a pest...");
        pestCombo.setClearButtonVisible(true);
        pestCombo.setWidth("280px");

        cropCombo.addValueChangeListener(event -> {
            Crop selectedCrop = event.getValue();
            if (selectedCrop != null) {
                List<Pest> cropPests = pestService.findByCropId(selectedCrop.getId());
                pestCombo.setItems(cropPests);
                if (cropPests.size() == 1) {
                    pestCombo.setValue(cropPests.get(0));
                } else {
                    pestCombo.clear();
                }
            } else {
                pestCombo.setItems(pestService.findAll());
                pestCombo.clear();
            }
        });

        Button searchBtn = new Button("Search Advisory", VaadinIcon.SEARCH.create(), e -> performSearch());
        searchBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        searchBtn.addClassName("fc-btn-primary");

        Button resetBtn = new Button("Show All", e -> {
            cropCombo.clear();
            pestCombo.setItems(pestService.findAll());
            pestCombo.clear();
            renderResults(advisoryService.findAll());
        });
        resetBtn.addClassName("fc-btn-secondary");

        HorizontalLayout row = new HorizontalLayout(cropCombo, pestCombo, searchBtn, resetBtn);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.END);
        row.getStyle().set("flex-wrap", "wrap").set("gap", "1rem");

        card.add(row);
        return card;
    }

    private void performSearch() {
        Long cropId = cropCombo.getValue() != null ? cropCombo.getValue().getId() : null;
        Long pestId = pestCombo.getValue() != null ? pestCombo.getValue().getId() : null;

        List<PesticideAdvisory> matches = advisoryService.search(cropId, pestId);
        renderResults(matches);

        securityService.getCurrentAccount().ifPresent(user -> {
            String cropName = cropCombo.getValue() != null ? cropCombo.getValue().getName() : "All Crops";
            String pestName = pestCombo.getValue() != null ? pestCombo.getValue().getName() : "All Pests";
            activityService.log(user.getEmail(),
                    "Searched advisory for " + cropName + " / " + pestName,
                    "Advisory",
                    "advisory");
        });
    }

    private void renderResults(List<PesticideAdvisory> advisories) {
        resultsContainer.removeAll();
        if (advisories.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("fc-card");
            empty.add(new Paragraph("No matching advisory records found for the selected crop and pest."));
            resultsContainer.add(empty);
            return;
        }

        Optional<UserAccount> currentUser = securityService.getCurrentAccount();
        for (PesticideAdvisory advisory : advisories) {
            boolean saved = currentUser
                    .map(user -> userService.isAdvisorySaved(user.getId(), advisory.getId()))
                    .orElse(false);

            resultsContainer.add(new AdvisoryDetailCard(
                    advisory,
                    saved,
                    currentUser.isPresent(),
                    selected -> {
                        UserAccount user = currentUser.get();
                        boolean nowSaved = userService.toggleSavedAdvisory(user.getId(), selected);
                        Notification.show(
                                nowSaved ? "Advisory saved to your profile." : "Advisory removed from saved list.",
                                2500,
                                Notification.Position.TOP_END
                        ).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        renderResults(advisories);
                    }
            ));
        }
    }
}
