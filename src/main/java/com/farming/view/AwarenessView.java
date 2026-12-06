package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.MediaCard;
import com.farming.component.PageHeader;
import com.farming.entity.AwarenessArticle;
import com.farming.security.SecurityService;
import com.farming.service.ActivityService;
import com.farming.service.AwarenessArticleService;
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
 * Page 9: Farming Awareness articles on soil & water conservation, pesticide safety, and seasonal tips.
 */
@Route(value = "awareness", layout = MainAppLayout.class)
@PageTitle("Farming Awareness | FarmCare")
@AnonymousAllowed
public class AwarenessView extends VerticalLayout {

    private final AwarenessArticleService articleService;
    private final SecurityService securityService;
    private final ActivityService activityService;

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final Div grid = new Div();

    public AwarenessView(AwarenessArticleService articleService,
                         SecurityService securityService,
                         ActivityService activityService) {
        this.articleService = articleService;
        this.securityService = securityService;
        this.activityService = activityService;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "KNOWLEDGE & EXTENSION",
                "Sustainable Farming Awareness",
                "Educational articles on organic transition, soil and water conservation, pesticide safety, and seasonal readiness."
        );

        HorizontalLayout filterBar = buildFilterBar();
        grid.addClassName("fc-grid-3");
        grid.getStyle().set("margin-top", "1.5rem");

        container.add(header, filterBar, grid);
        add(container);

        refreshCards();
    }

    private HorizontalLayout buildFilterBar() {
        searchField.setPlaceholder("Search awareness articles...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshCards());
        searchField.setWidth("320px");

        List<String> categories = new ArrayList<>();
        categories.add("All Topics");
        categories.addAll(articleService.findCategories());
        categoryFilter.setItems(categories);
        categoryFilter.setValue("All Topics");
        categoryFilter.setWidth("260px");
        categoryFilter.addValueChangeListener(e -> refreshCards());

        HorizontalLayout bar = new HorizontalLayout(searchField, categoryFilter);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.getStyle().set("margin-top", "1.35rem").set("flex-wrap", "wrap").set("gap", "0.85rem");
        return bar;
    }

    private void refreshCards() {
        grid.removeAll();
        List<AwarenessArticle> articles = articleService.search(searchField.getValue(), categoryFilter.getValue());
        if (articles.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("fc-card");
            empty.add(new Paragraph("No awareness articles matched your filter."));
            grid.add(empty);
            return;
        }
        for (AwarenessArticle article : articles) {
            String meta = (article.getAuthor() != null ? article.getAuthor() : "FarmCare") +
                    " • " + article.getReadTimeMinutes() + " min read";
            grid.add(new MediaCard(
                    article.getImageUrl(),
                    article.getCategory(),
                    null,
                    article.getTitle(),
                    article.getSummary(),
                    meta,
                    () -> openArticleDialog(article)
            ));
        }
    }

    private void openArticleDialog(AwarenessArticle article) {
        securityService.getCurrentAccount().ifPresent(user ->
                activityService.log(user.getEmail(), "Read awareness article: " + article.getTitle(), "Awareness", "awareness"));

        Dialog dialog = new Dialog();
        dialog.setWidth("min(700px, 95vw)");
        dialog.setHeaderTitle(article.getTitle());

        VerticalLayout body = new VerticalLayout();
        body.setPadding(false);
        body.setSpacing(true);

        Image img = new Image(article.getImageUrl(), article.getTitle());
        img.addClassName("fc-card-image");
        img.getStyle().set("height", "220px");

        Span cat = new Span(article.getCategory() + " • " + article.getReadTimeMinutes() + " min read");
        cat.addClassName("fc-badge");

        Span byline = new Span("By " + article.getAuthor() + " | Published " + article.getPublishedDate());
        byline.getStyle().set("font-size", "0.85rem").set("color", "#5C6B61");

        Paragraph summary = new Paragraph(article.getSummary());
        summary.getStyle().set("font-weight", "600").set("color", "#1B5E36");

        Paragraph content = new Paragraph(article.getContent());
        content.getStyle().set("line-height", "1.7").set("color", "#26332A");

        body.add(img, cat, byline, summary, content);

        Button close = new Button("Close", e -> dialog.close());
        close.addClassName("fc-btn-primary");
        dialog.add(body);
        dialog.getFooter().add(close);
        dialog.open();
    }
}
