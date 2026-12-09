package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.MediaCard;
import com.farming.component.PageHeader;
import com.farming.entity.OrganicSolution;
import com.farming.security.SecurityService;
import com.farming.service.ActivityService;
import com.farming.service.OrganicSolutionService;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Page 8: Organic Farming Solutions covering neem, composting, rotation, intercropping,
 * biological pest control, natural prevention, and soil health management.
 */
@Route(value = "organic", layout = MainAppLayout.class)
@PageTitle("Organic Farming Solutions | FarmCare")
@AnonymousAllowed
public class OrganicSolutionsView extends VerticalLayout implements BeforeEnterObserver {

    private final OrganicSolutionService organicService;
    private final SecurityService securityService;
    private final ActivityService activityService;

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final Div grid = new Div();

    public OrganicSolutionsView(OrganicSolutionService organicService,
                                SecurityService securityService,
                                ActivityService activityService) {
        this.organicService = organicService;
        this.securityService = securityService;
        this.activityService = activityService;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "ECOLOGICAL FARMING",
                "Organic Farming & Natural Pest Management",
                "Explore chemical-free solutions across neem management, composting, crop rotation, " +
                "intercropping, biological control, natural prevention, and soil health."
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
        event.getLocation().getQueryParameters().getSingleParameter("category").ifPresent(cat -> {
            categoryFilter.setValue(cat);
            refreshCards();
        });
    }

    private HorizontalLayout buildFilterBar() {
        searchField.setPlaceholder("Search organic techniques...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshCards());
        searchField.setWidth("320px");

        List<String> categories = new ArrayList<>();
        categories.add("All Categories");
        categories.addAll(organicService.findCategories());
        categoryFilter.setItems(categories);
        categoryFilter.setValue("All Categories");
        categoryFilter.setWidth("280px");
        categoryFilter.addValueChangeListener(e -> refreshCards());

        HorizontalLayout bar = new HorizontalLayout(searchField, categoryFilter);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.getStyle().set("margin-top", "1.35rem").set("flex-wrap", "wrap").set("gap", "0.85rem");
        return bar;
    }

    private void refreshCards() {
        grid.removeAll();
        List<OrganicSolution> solutions = organicService.search(searchField.getValue(), categoryFilter.getValue());
        if (solutions.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("fc-card");
            empty.add(new Paragraph("No organic solutions matched your filter."));
            grid.add(empty);
            return;
        }
        for (OrganicSolution sol : solutions) {
            grid.add(new MediaCard(
                    sol.getImageUrl(),
                    sol.getCategory(),
                    null,
                    sol.getTitle(),
                    sol.getSummary(),
                    "Benefits: " + (sol.getBenefits() != null ? sol.getBenefits() : "Eco-friendly crop care"),
                    () -> openDetailDialog(sol)
            ));
        }
    }

    private void openDetailDialog(OrganicSolution sol) {
        securityService.getCurrentAccount().ifPresent(user ->
                activityService.log(user.getEmail(), "Explored organic method: " + sol.getTitle(), "Organic", "organic"));

        Dialog dialog = new Dialog();
        dialog.setWidth("min(680px, 95vw)");
        dialog.setHeaderTitle(sol.getTitle());

        VerticalLayout body = new VerticalLayout();
        body.setPadding(false);
        body.setSpacing(true);

        Image img = new Image(sol.getImageUrl(), sol.getTitle());
        img.addClassName("fc-card-image");
        img.getStyle().set("height", "210px");

        Span cat = new Span(sol.getCategory());
        cat.addClassName("fc-badge");

        Paragraph summary = new Paragraph(sol.getSummary());

        H4 stepsHeading = new H4("Step-by-Step Implementation");
        stepsHeading.getStyle().set("margin", "0.4rem 0 0 0").set("color", "#1B5E36");
        Pre steps = new Pre(sol.getImplementationSteps());
        steps.getStyle()
                .set("white-space", "pre-wrap")
                .set("font-family", "inherit")
                .set("background", "#F7FAF7")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "10px")
                .set("padding", "0.9rem")
                .set("margin", "0")
                .set("line-height", "1.6");

        H4 benefitsHeading = new H4("Ecological & Yield Benefits");
        benefitsHeading.getStyle().set("margin", "0.4rem 0 0 0").set("color", "#1B5E36");
        Paragraph benefits = new Paragraph(sol.getBenefits());
        benefits.getStyle().set("margin", "0").set("color", "#26332A");

        body.add(img, cat, summary, stepsHeading, steps, benefitsHeading, benefits);

        Button close = new Button("Close", e -> dialog.close());
        close.addClassName("fc-btn-primary");
        dialog.add(body);
        dialog.getFooter().add(close);
        dialog.open();
    }
}
