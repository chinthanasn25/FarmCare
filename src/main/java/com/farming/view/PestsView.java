package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.MediaCard;
import com.farming.component.PageHeader;
import com.farming.entity.Crop;
import com.farming.entity.Pest;
import com.farming.security.SecurityService;
import com.farming.service.ActivityService;
import com.farming.service.CropService;
import com.farming.service.PestService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

/**
 * Page 6: Pest Information directory with crop filter, symptom search, and prevention guidance.
 */
@Route(value = "pests", layout = MainAppLayout.class)
@PageTitle("Pest Information | FarmCare")
@AnonymousAllowed
public class PestsView extends VerticalLayout implements BeforeEnterObserver {

    private final PestService pestService;
    private final CropService cropService;
    private final SecurityService securityService;
    private final ActivityService activityService;

    private final TextField searchField = new TextField();
    private final ComboBox<Crop> cropFilter = new ComboBox<>();
    private final Div grid = new Div();

    public PestsView(PestService pestService,
                     CropService cropService,
                     SecurityService securityService,
                     ActivityService activityService) {
        this.pestService = pestService;
        this.cropService = cropService;
        this.securityService = securityService;
        this.activityService = activityService;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "PEST DIAGNOSTICS",
                "Crop Pest & Disease Information",
                "Identify field symptoms early, understand crop damage risks, and apply preventive non-chemical controls."
        );

        HorizontalLayout filterBar = buildFilterBar();
        grid.addClassName("fc-grid-3");
        grid.getStyle().set("margin-top", "1.5rem");

        container.add(header, filterBar, grid);
        add(container);

        refreshCards();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("crop").ifPresent(cropName -> {
            cropService.findAll().stream()
                    .filter(c -> c.getName().equalsIgnoreCase(cropName.trim()))
                    .findFirst()
                    .ifPresent(matched -> {
                        cropFilter.setValue(matched);
                        refreshCards();
                    });
        });
    }

    private HorizontalLayout buildFilterBar() {
        searchField.setPlaceholder("Search pests or symptoms...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshCards());
        searchField.setWidth("320px");

        cropFilter.setPlaceholder("Filter by Crop (All)");
        cropFilter.setItems(cropService.findAll());
        cropFilter.setItemLabelGenerator(Crop::getName);
        cropFilter.setClearButtonVisible(true);
        cropFilter.addValueChangeListener(e -> refreshCards());

        HorizontalLayout bar = new HorizontalLayout(searchField, cropFilter);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.getStyle().set("margin-top", "1.35rem").set("flex-wrap", "wrap").set("gap", "0.85rem");
        return bar;
    }

    private void refreshCards() {
        grid.removeAll();
        Long cropId = cropFilter.getValue() != null ? cropFilter.getValue().getId() : null;
        List<Pest> pests = pestService.search(searchField.getValue(), cropId);
        if (pests.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("fc-card");
            empty.add(new Paragraph("No pest records matched your filter."));
            grid.add(empty);
            return;
        }

        for (Pest pest : pests) {
            String riskClass = "High".equalsIgnoreCase(pest.getRiskLevel())
                    ? "fc-badge-risk-high"
                    : "fc-badge-risk-moderate";
            String badgeText = pest.getAffectedCrop().getName() + " • " + pest.getRiskLevel() + " Risk";
            String preview = "Symptoms: " + pest.getSymptoms();
            String meta = "Prevention: " + truncate(pest.getPreventionMethods(), 72);

            grid.add(new MediaCard(
                    pest.getImageUrl(),
                    badgeText,
                    riskClass,
                    pest.getName(),
                    preview,
                    meta,
                    () -> openPestDialog(pest)
            ));
        }
    }

    private void openPestDialog(Pest pest) {
        securityService.getCurrentAccount().ifPresent(user ->
                activityService.log(user.getEmail(), "Inspected pest guide: " + pest.getName(), "Pests", "pests"));

        Dialog dialog = new Dialog();
        dialog.setWidth("min(680px, 95vw)");
        dialog.setHeaderTitle(pest.getName() + " (" + pest.getScientificName() + ")");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);

        Image img = new Image(pest.getImageUrl(), pest.getName());
        img.addClassName("fc-card-image");
        img.getStyle().set("height", "210px");

        Span badge = new Span("Affected Crop: " + pest.getAffectedCrop().getName() + " | Risk: " + pest.getRiskLevel());
        badge.addClassName("fc-badge");

        content.add(
                img,
                badge,
                detailSection("Field Symptoms", pest.getSymptoms()),
                detailSection("Crop Damage Information", pest.getDamageInfo()),
                detailSection("Preventive & Organic Control Methods", pest.getPreventionMethods())
        );

        Button advisoryBtn = new Button("View Safety Advisory", VaadinIcon.SHIELD.create(), e -> {
            dialog.close();
            UI.getCurrent().navigate(AdvisoryView.class);
        });
        advisoryBtn.addClassName("fc-btn-primary");

        Button closeBtn = new Button("Close", e -> dialog.close());
        dialog.add(content);
        dialog.getFooter().add(advisoryBtn, closeBtn);
        dialog.open();
    }

    private Div detailSection(String heading, String body) {
        Div box = new Div();
        box.setWidthFull();
        box.getStyle()
                .set("background", "#F7FAF7")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "10px")
                .set("padding", "0.9rem");
        H4 h = new H4(heading);
        h.getStyle().set("margin", "0 0 0.35rem 0").set("color", "#1B5E36");
        Paragraph p = new Paragraph(body);
        p.getStyle().set("margin", "0").set("color", "#26332A").set("line-height", "1.55");
        box.add(h, p);
        return box;
    }

    private String truncate(String text, int max) {
        if (text == null || text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 3) + "...";
    }
}
