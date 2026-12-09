package com.farming.view;

import java.util.List;

import com.farming.component.AgriVoiceFactory;
import com.farming.component.FooterComponent;
import com.farming.component.PublicNavbar;
import com.farming.entity.AwarenessArticle;
import com.farming.security.SecurityService;
import com.farming.service.AwarenessArticleService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Page 1: Public landing page introducing FarmCare's pesticide safety and organic farming mission.
 */
@Route("")
@PageTitle("FarmCare | Smart Farming for a Greener Tomorrow")
@AnonymousAllowed
public class HomeView extends VerticalLayout {

    public HomeView(SecurityService securityService,
                    AwarenessArticleService articleService,
                    AgriVoiceFactory agriVoiceFactory) {
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        add(new PublicNavbar(securityService));

        Div container = new Div();
        container.addClassName("fc-container");

        container.add(
                buildHero(securityService),
                buildFeaturesSection(),
                buildBenefitsSection(),
                buildAwarenessSection(articleService)
        );

        add(container, new FooterComponent(), agriVoiceFactory.createWidget());
    }

    private Div buildHero(SecurityService securityService) {
        Div hero = new Div();
        hero.addClassName("fc-hero");

        Div content = new Div();
        content.addClassName("fc-hero-content");

        Div pill = new Div();
        pill.addClassName("fc-hero-pill");
        Icon leaf = VaadinIcon.LIGHTBULB.create();
        leaf.setSize("16px");
        pill.add(leaf, new Span("Pesticide Safety & Organic Farming Platform"));

        H1 heading = new H1("Smart Farming for a Greener Tomorrow.");
        Paragraph subtitle = new Paragraph(
                "Empowering farmers with clear crop and pest insights, label-compliant pesticide safety guidance, " +
                "and proven organic farming alternatives that protect soil health, water, and harvests."
        );

        HorizontalLayout ctaRow = new HorizontalLayout();
        ctaRow.setSpacing(true);
        ctaRow.getStyle().set("flex-wrap", "wrap");

        Button getStartedBtn = new Button("Get Started", VaadinIcon.ARROW_RIGHT.create(), e -> {
            if (securityService.isLoggedIn()) {
                UI.getCurrent().navigate(FarmerDashboardView.class);
            } else {
                UI.getCurrent().navigate(RegisterView.class);
            }
        });
        getStartedBtn.setIconAfterText(true);
        getStartedBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        getStartedBtn.getStyle()
                .set("background", "#4CAF50")
                .set("color", "#FFFFFF")
                .set("border-radius", "10px")
                .set("font-weight", "700");

        Button organicBtn = new Button("Explore Organic Farming", VaadinIcon.LIGHTBULB.create(),
                e -> UI.getCurrent().navigate(OrganicSolutionsView.class));
        organicBtn.addThemeVariants(ButtonVariant.LUMO_LARGE);
        organicBtn.addClassName("fc-btn-hero-outline");

        ctaRow.add(getStartedBtn, organicBtn);
        content.add(pill, heading, subtitle, ctaRow);
        hero.add(content);
        return hero;
    }

    private Div buildFeaturesSection() {
        Div section = new Div();
        section.getElement().setAttribute("id", "features");
        section.getStyle().set("margin-top", "3.25rem");

        section.add(sectionHeading("CORE PLATFORM CAPABILITIES",
                "Everything Farmers Need in One Unified Workspace",
                "Navigate from pest identification to compliant safety guidance and biological alternatives."));

        Div grid = new Div();
        grid.addClassName("fc-grid-4");

        grid.add(
                featureCard(VaadinIcon.SHIELD, "Pesticide Usage Advisory",
                        "Search crop-and-pest advisories with protective gear, label compliance, storage, and waiting period rules.",
                        "advisory"),
                featureCard(VaadinIcon.CHECK_CIRCLE, "Crop Intelligence",
                        "Explore cultivation guides, soil suitability, and seasonal water needs for Rice, Tomato, Cotton, Wheat, Potato, and Chilli.",
                        "crops"),
                featureCard(VaadinIcon.BUG, "Pest & Disease Library",
                        "Identify field symptoms early, review crop damage patterns, and apply non-chemical prevention strategies.",
                        "pests"),
                featureCard(VaadinIcon.LIGHTBULB, "Organic IPM Solutions",
                        "Adopt neem management, composting, crop rotation, intercropping, and biological predators.",
                        "organic")
        );

        section.add(grid);
        return section;
    }

    private Div featureCard(VaadinIcon iconType, String title, String text, String route) {
        Div card = new Div();
        card.addClassNames("fc-card", "fc-card-interactive");
        card.getStyle().set("cursor", "pointer");

        Div iconBox = new Div();
        iconBox.addClassName("fc-stat-icon");
        iconBox.add(iconType.create());

        H3 h3 = new H3(title);
        h3.getStyle().set("margin", "1rem 0 0.45rem 0").set("color", "#1B5E36").set("font-size", "1.08rem");

        Paragraph p = new Paragraph(text);
        p.getStyle().set("margin", "0 0 1rem 0").set("color", "#5C6B61").set("font-size", "0.92rem").set("line-height", "1.55");

        Span link = new Span("Open Module →");
        link.getStyle().set("color", "#1B5E36").set("font-weight", "600").set("font-size", "0.88rem");

        card.add(iconBox, h3, p, link);
        card.addClickListener(e -> UI.getCurrent().navigate(route));
        return card;
    }

    private Div buildBenefitsSection() {
        Div section = new Div();
        section.getElement().setAttribute("id", "about");
        section.getStyle().set("margin-top", "3.5rem");

        Div panel = new Div();
        panel.addClassName("fc-card");
        panel.getStyle()
                .set("background", "linear-gradient(135deg, #FFFFFF 0%, #E8F5E9 100%)")
                .set("padding", "2.25rem");

        panel.add(sectionHeading("WHY FARMCARE",
                "Designed for Safer Fields, Healthier Soil, and Confident Decisions",
                "Built to replace guesswork with verified agricultural safety workflows and ecological awareness."));

        Div grid = new Div();
        grid.addClassName("fc-grid-3");
        grid.add(
                benefitItem(VaadinIcon.CHECK_CIRCLE, "Label-First Pesticide Safety",
                        "Emphasizes protective equipment (PPE), storage safety, and Pre-Harvest Intervals without fabricating unverified dosages."),
                benefitItem(VaadinIcon.HEART, "Soil & Pollinator Protection",
                        "Encourages neem botanicals, trap crops, and biological control before resorting to synthetic interventions."),
                benefitItem(VaadinIcon.MOBILE, "Accessible Everywhere",
                        "Responsive design engineered for field use across smartphones, tablets, laptops, and desktops.")
        );

        panel.add(grid);
        section.add(panel);
        return section;
    }

    private Div benefitItem(VaadinIcon iconType, String title, String body) {
        Div item = new Div();
        item.getStyle()
                .set("background", "#FFFFFF")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "14px")
                .set("padding", "1.35rem");

        HorizontalLayout top = new HorizontalLayout(iconType.create(), new H4(title));
        top.setAlignItems(FlexComponent.Alignment.CENTER);
        top.setSpacing(true);
        top.getStyle().set("color", "#1B5E36");
        top.getComponentAt(1).getElement().getStyle().set("margin", "0").set("color", "#1B5E36");

        Paragraph p = new Paragraph(body);
        p.getStyle().set("margin", "0.65rem 0 0 0").set("color", "#5C6B61").set("font-size", "0.92rem").set("line-height", "1.55");

        item.add(top, p);
        return item;
    }

    private Div buildAwarenessSection(AwarenessArticleService articleService) {
        Div section = new Div();
        section.getStyle().set("margin-top", "3.5rem");

        HorizontalLayout headerRow = new HorizontalLayout();
        headerRow.setWidthFull();
        headerRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        headerRow.setAlignItems(FlexComponent.Alignment.END);
        headerRow.getStyle().set("flex-wrap", "wrap").set("gap", "1rem").set("margin-bottom", "1.25rem");

        Div titles = sectionHeading("FARMING AWARENESS",
                "Sustainable Agriculture & Conservation Guides",
                "Practical field articles on water conservation, soil health, and safe crop protection.");

        Button allBtn = new Button("Explore All Articles", VaadinIcon.BOOK.create(),
                e -> UI.getCurrent().navigate(AwarenessView.class));
        allBtn.addClassName("fc-btn-secondary");

        headerRow.add(titles, allBtn);

        Div grid = new Div();
        grid.addClassName("fc-grid-3");

        List<AwarenessArticle> articles = articleService.findAll().stream().limit(3).toList();
        for (AwarenessArticle article : articles) {
            Div card = new Div();
            card.addClassNames("fc-card", "fc-card-interactive");
            card.getStyle().set("cursor", "pointer");

            Image img = new Image(article.getImageUrl(), article.getTitle());
            img.addClassName("fc-card-image");

            Span badge = new Span(article.getCategory());
            badge.addClassName("fc-badge");
            badge.getStyle().set("margin-top", "0.85rem");

            H3 h3 = new H3(article.getTitle());
            h3.getStyle().set("margin", "0.55rem 0 0.4rem 0").set("color", "#1B5E36").set("font-size", "1.06rem");

            Paragraph summary = new Paragraph(article.getSummary());
            summary.getStyle().set("margin", "0").set("color", "#5C6B61").set("font-size", "0.9rem").set("line-height", "1.5");

            card.add(img, badge, h3, summary);
            card.addClickListener(e -> UI.getCurrent().navigate(AwarenessView.class));
            grid.add(card);
        }

        section.add(headerRow, grid);
        return section;
    }

    private Div sectionHeading(String eyebrow, String title, String subtitle) {
        Div box = new Div();
        box.getStyle().set("margin-bottom", "1.35rem");

        Span badge = new Span(eyebrow);
        badge.addClassName("fc-badge");

        H2 h2 = new H2(title);
        h2.getStyle().set("margin", "0.6rem 0 0.35rem 0").set("color", "#1B5E36");

        Paragraph p = new Paragraph(subtitle);
        p.getStyle().set("margin", "0").set("color", "#5C6B61").set("max-width", "680px");

        box.add(badge, h2, p);
        return box;
    }
}
