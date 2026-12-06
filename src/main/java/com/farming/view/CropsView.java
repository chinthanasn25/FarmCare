package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.MediaCard;
import com.farming.component.PageHeader;
import com.farming.entity.Crop;
import com.farming.security.SecurityService;
import com.farming.service.ActivityService;
import com.farming.service.CropService;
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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.ArrayList;
import java.util.List;

/**
 * Page 5: Crop Information catalog with search, category filter, and detailed cultivation dialog.
 */
@Route(value = "crops", layout = MainAppLayout.class)
@PageTitle("Crop Information | FarmCare")
@AnonymousAllowed
public class CropsView extends VerticalLayout {

    private final CropService cropService;
    private final SecurityService securityService;
    private final ActivityService activityService;

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final Div grid = new Div();

    public CropsView(CropService cropService, SecurityService securityService, ActivityService activityService) {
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
                "CROP DIRECTORY",
                "Crop Cultivation & Growing Information",
                "Search major crops, compare soil and irrigation requirements, and inspect seasonal best practices."
        );

        HorizontalLayout filterBar = buildFilterBar();
        grid.addClassName("fc-grid-3");
        grid.getStyle().set("margin-top", "1.5rem");

        container.add(header, filterBar, grid);
        add(container);

        refreshCards();
    }

    private HorizontalLayout buildFilterBar() {
        searchField.setPlaceholder("Search crops by name, season, or description...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshCards());
        searchField.setWidth("340px");

        List<String> categories = new ArrayList<>();
        categories.add("All Categories");
        categories.addAll(cropService.findDistinctCategories());
        categoryFilter.setItems(categories);
        categoryFilter.setValue("All Categories");
        categoryFilter.setPlaceholder("Filter by category");
        categoryFilter.addValueChangeListener(e -> refreshCards());

        HorizontalLayout bar = new HorizontalLayout(searchField, categoryFilter);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.getStyle().set("margin-top", "1.35rem").set("flex-wrap", "wrap").set("gap", "0.85rem");
        return bar;
    }

    private void refreshCards() {
        grid.removeAll();
        List<Crop> crops = cropService.search(searchField.getValue(), categoryFilter.getValue());
        if (crops.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("fc-card");
            empty.add(new Paragraph("No crops matched your search criteria. Try clearing filters."));
            grid.add(empty);
            return;
        }
        for (Crop crop : crops) {
            String meta = "Season: " + (crop.getGrowingSeason() != null ? crop.getGrowingSeason() : "Seasonal");
            grid.add(new MediaCard(
                    crop.getImageUrl(),
                    crop.getCategory(),
                    null,
                    crop.getName(),
                    crop.getDescription(),
                    meta,
                    () -> openCropDialog(crop)
            ));
        }
    }

    private void openCropDialog(Crop crop) {
        securityService.getCurrentAccount().ifPresent(user ->
                activityService.log(user.getEmail(), "Viewed crop guide: " + crop.getName(), "Crops", "crops"));

        Dialog dialog = new Dialog();
        dialog.setWidth("min(680px, 95vw)");
        dialog.setHeaderTitle(crop.getName() + " — Cultivation Guide");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);

        Image img = new Image(crop.getImageUrl(), crop.getName());
        img.addClassName("fc-card-image");
        img.getStyle().set("height", "220px");

        Span catBadge = new Span(crop.getCategory());
        catBadge.addClassName("fc-badge");

        Paragraph desc = new Paragraph(crop.getDescription());

        Div specs = new Div();
        specs.addClassName("fc-grid-2");
        specs.setWidthFull();
        specs.add(
                specCard("Growing Season", crop.getGrowingSeason()),
                specCard("Soil Type", crop.getSoilType()),
                specCard("Climate Range", crop.getClimateInfo()),
                specCard("Water Requirement", crop.getWaterRequirement())
        );

        H4 guideTitle = new H4("Recommended Growing Practices");
        guideTitle.getStyle().set("margin", "0.5rem 0 0 0").set("color", "#1B5E36");
        Paragraph guide = new Paragraph(crop.getGrowingGuide());
        guide.getStyle().set("margin", "0").set("line-height", "1.6").set("color", "#26332A");

        content.add(img, catBadge, desc, specs, guideTitle, guide);

        Button pestsBtn = new Button("Check Pests", VaadinIcon.BUG.create(), e -> {
            dialog.close();
            UI.getCurrent().navigate(PestsView.class);
        });
        pestsBtn.addClassName("fc-btn-secondary");

        Button advisoryBtn = new Button("Open Advisory", VaadinIcon.SHIELD.create(), e -> {
            dialog.close();
            UI.getCurrent().navigate(AdvisoryView.class);
        });
        advisoryBtn.addClassName("fc-btn-primary");

        Button closeBtn = new Button("Close", e -> dialog.close());

        dialog.add(content);
        dialog.getFooter().add(pestsBtn, advisoryBtn, closeBtn);
        dialog.open();
    }

    private Div specCard(String label, String value) {
        Div box = new Div();
        box.getStyle()
                .set("background", "#F7FAF7")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "10px")
                .set("padding", "0.75rem");
        Span l = new Span(label);
        l.getStyle().set("font-size", "0.78rem").set("font-weight", "700").set("color", "#5C6B61").set("display", "block");
        Span v = new Span(value != null ? value : "-");
        v.getStyle().set("font-size", "0.9rem").set("color", "#1B5E36").set("font-weight", "600");
        box.add(l, v);
        return box;
    }
}
