package com.farming.view;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.farming.component.MainAppLayout;
import com.farming.component.PageHeader;
import com.farming.component.StatCard;
import com.farming.entity.ActivityLog;
import com.farming.entity.OrganicSolution;
import com.farming.entity.PesticideAdvisory;
import com.farming.entity.UserAccount;
import com.farming.security.SecurityService;
import com.farming.service.ActivityService;
import com.farming.service.AdvisoryService;
import com.farming.service.CropService;
import com.farming.service.OrganicSolutionService;
import com.farming.service.PestService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import jakarta.annotation.security.PermitAll;

/**
 * Page 4: Authenticated Farmer Dashboard with KPI overview, quick actions, tips, and activity feed.
 */
@Route(value = "dashboard", layout = MainAppLayout.class)
@PageTitle("Farmer Dashboard | FarmCare")
@PermitAll
public class FarmerDashboardView extends VerticalLayout {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    public FarmerDashboardView(SecurityService securityService,
                               CropService cropService,
                               PestService pestService,
                               AdvisoryService advisoryService,
                               OrganicSolutionService organicService,
                               ActivityService activityService) {
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        UserAccount farmer = securityService.getCurrentAccount().orElse(null);
        String name = farmer != null ? farmer.getFullName() : "Farmer";
        String locationLabel = farmer != null && farmer.getLocation() != null && !farmer.getLocation().isBlank()
                ? farmer.getLocation() + (farmer.getState() != null && !farmer.getState().isBlank() ? ", " + farmer.getState() : "")
                : "Registered FarmCare Member";

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "FARMER DASHBOARD",
                "Welcome back, " + name,
                "Location: " + locationLabel + " — Monitor crops, inspect pest risks, and prioritize safe organic farming practices."
        );

        Div statsGrid = new Div();
        statsGrid.addClassName("fc-grid-4");
        statsGrid.getStyle().set("margin-top", "1.5rem");
        statsGrid.add(
                new StatCard("Available Crops", String.valueOf(cropService.count()), "View crop profiles →", VaadinIcon.CHECK_CIRCLE, "crops"),
                new StatCard("Registered Pests", String.valueOf(pestService.count()), "Inspect pest guides →", VaadinIcon.BUG, "pests"),
                new StatCard("Pesticide Advisories", String.valueOf(advisoryService.count()), "Search safety rules →", VaadinIcon.SHIELD, "advisory"),
                new StatCard("Organic Solutions", String.valueOf(organicService.count()), "Explore organic IPM →", VaadinIcon.LIGHTBULB, "organic")
        );

        Div quickActionsSection = buildQuickActions();
        Div middleGrid = buildMiddleGrid(farmer, advisoryService, organicService, activityService);

        container.add(header, statsGrid, quickActionsSection, middleGrid);
        add(container);
    }

    private Div buildQuickActions() {
        Div wrap = new Div();
        wrap.getStyle().set("margin-top", "1.75rem");

        H3 heading = new H3("Quick Actions");
        heading.getStyle().set("margin", "0 0 0.85rem 0").set("color", "#1B5E36");

        Div grid = new Div();
        grid.addClassName("fc-grid-4");
        grid.add(
                quickActionCard("AI Plant Doctor", "Scan crop or leaf photo with AI", VaadinIcon.CAMERA, "plant-doctor"),
                quickActionCard("Check Pesticide Advisory", "Select crop & pest for label safety", VaadinIcon.SHIELD, "advisory"),
                quickActionCard("Browse Crop Guides", "Soil, climate & irrigation needs", VaadinIcon.CHECK_CIRCLE, "crops"),
                quickActionCard("Organic Farming Hub", "Neem, compost & biocontrol", VaadinIcon.LIGHTBULB, "organic"),
                quickActionCard("My Farmer Profile", "Details & saved advisories", VaadinIcon.USER_CARD, "profile")
        );

        wrap.add(heading, grid);
        return wrap;
    }

    private Div quickActionCard(String title, String desc, VaadinIcon icon, String route) {
        Div card = new Div();
        card.addClassNames("fc-card", "fc-card-interactive");
        card.getStyle().set("cursor", "pointer").set("padding", "1.15rem");

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);

        Div iconBox = new Div();
        iconBox.addClassName("fc-stat-icon");
        iconBox.add(icon.create());

        VerticalLayout text = new VerticalLayout();
        text.setPadding(false);
        text.setSpacing(false);
        Span t = new Span(title);
        t.getStyle().set("font-weight", "700").set("color", "#1B5E36").set("font-size", "0.95rem");
        Span d = new Span(desc);
        d.getStyle().set("color", "#5C6B61").set("font-size", "0.82rem");
        text.add(t, d);

        row.add(iconBox, text);
        card.add(row);
        card.addClickListener(e -> UI.getCurrent().navigate(route));
        return card;
    }

    private Div buildMiddleGrid(UserAccount farmer,
                                AdvisoryService advisoryService,
                                OrganicSolutionService organicService,
                                ActivityService activityService) {
        Div grid = new Div();
        grid.addClassName("fc-grid-2");
        grid.getStyle().set("margin-top", "1.75rem");

        // Left column: Profile Summary + Tip of the Day + Organic Awareness
        VerticalLayout leftCol = new VerticalLayout();
        leftCol.setPadding(false);
        leftCol.setSpacing(true);

        Div profileCard = new Div();
        profileCard.addClassName("fc-card");
        profileCard.setWidthFull();
        H3 profileTitle = new H3("Farmer Profile Summary");
        profileTitle.getStyle().set("margin", "0 0 0.75rem 0").set("color", "#1B5E36");
        String email = farmer != null ? farmer.getEmail() : "-";
        String phone = farmer != null ? farmer.getMobileNumber() : "-";
        int savedCount = farmer != null ? farmer.getSavedAdvisories().size() : 0;
        profileCard.add(
                profileTitle,
                profileLine("Email", email),
                profileLine("Mobile", phone),
                profileLine("Saved Advisories", savedCount + " bookmarked")
        );
        Button editProfileBtn = new Button("Open Full Profile", e -> UI.getCurrent().navigate(ProfileView.class));
        editProfileBtn.addClassName("fc-btn-secondary");
        editProfileBtn.getStyle().set("margin-top", "0.85rem");
        profileCard.add(editProfileBtn);

        Div tipCard = new Div();
        tipCard.addClassName("fc-card");
        tipCard.setWidthFull();
        tipCard.getStyle().set("background", "linear-gradient(135deg, #1B5E36, #2E7D32)").set("color", "#FFFFFF");
        Span tipBadge = new Span("FARMING TIP OF THE DAY");
        tipBadge.getStyle()
                .set("background", "rgba(255,255,255,0.18)")
                .set("padding", "0.28rem 0.7rem")
                .set("border-radius", "999px")
                .set("font-size", "0.75rem")
                .set("font-weight", "700");
        H3 tipTitle = new H3("Scout Before You Spray");
        tipTitle.getStyle().set("color", "#FFFFFF").set("margin", "0.75rem 0 0.4rem 0");
        Paragraph tipBody = new Paragraph(
                "Inspect at least 20 plants per plot early in the morning before choosing any pest treatment. " +
                "Often, yellow sticky traps, neem sprays, and preserving ladybird beetles keep pests below damaging thresholds."
        );
        tipBody.getStyle().set("color", "rgba(255,255,255,0.92)").set("margin", "0").set("line-height", "1.55");
        tipCard.add(tipBadge, tipTitle, tipBody);

        Div organicCard = new Div();
        organicCard.addClassName("fc-card");
        organicCard.setWidthFull();
        H3 orgTitle = new H3("Organic Farming Awareness");
        orgTitle.getStyle().set("margin", "0 0 0.55rem 0").set("color", "#1B5E36");
        List<OrganicSolution> featured = organicService.findAll().stream().limit(2).toList();
        organicCard.add(orgTitle);
        for (OrganicSolution sol : featured) {
            Div mini = new Div();
            mini.getStyle()
                    .set("background", "#F7FAF7")
                    .set("border", "1px solid #DCE7DF")
                    .set("border-radius", "10px")
                    .set("padding", "0.75rem 0.9rem")
                    .set("margin-bottom", "0.6rem");
            Span sTitle = new Span(sol.getTitle());
            sTitle.getStyle().set("font-weight", "600").set("color", "#1B5E36").set("display", "block");
            Span sCat = new Span(sol.getCategory());
            sCat.getStyle().set("font-size", "0.8rem").set("color", "#4CAF50");
            mini.add(sTitle, sCat);
            organicCard.add(mini);
        }
        Button exploreOrgBtn = new Button("Explore Organic Solutions", e -> UI.getCurrent().navigate(OrganicSolutionsView.class));
        exploreOrgBtn.addClassName("fc-btn-secondary");
        organicCard.add(exploreOrgBtn);

        leftCol.add(profileCard, tipCard, organicCard);

        // Right column: Recently Viewed Advisory + Recent Activity
        VerticalLayout rightCol = new VerticalLayout();
        rightCol.setPadding(false);
        rightCol.setSpacing(true);

        Div recentAdvisoryCard = new Div();
        recentAdvisoryCard.addClassName("fc-card");
        recentAdvisoryCard.setWidthFull();
        H3 advHeading = new H3("Recently Highlighted Advisory");
        advHeading.getStyle().set("margin", "0 0 0.7rem 0").set("color", "#1B5E36");
        recentAdvisoryCard.add(advHeading);

        List<PesticideAdvisory> advisories = advisoryService.findAll();
        if (!advisories.isEmpty()) {
            PesticideAdvisory latest = advisories.get(0);
            Span demoTag = new Span(latest.getDataStatusLabel());
            demoTag.addClassNames("fc-badge", "fc-badge-demo");
            H4 advName = new H4(latest.getCrop().getName() + " — " + latest.getPest().getName());
            advName.getStyle().set("margin", "0.65rem 0 0.35rem 0").set("color", "#26332A");
            Paragraph advNote = new Paragraph(latest.getSafetyPrecautions());
            advNote.getStyle().set("color", "#5C6B61").set("font-size", "0.9rem").set("line-height", "1.55");
            Button openAdvBtn = new Button("Open Pesticide Advisory", VaadinIcon.SHIELD.create(),
                    e -> UI.getCurrent().navigate(AdvisoryView.class));
            openAdvBtn.addClassName("fc-btn-primary");
            recentAdvisoryCard.add(demoTag, advName, advNote, openAdvBtn);
        }

        Div activityCard = new Div();
        activityCard.addClassName("fc-card");
        activityCard.setWidthFull();
        H3 actHeading = new H3("Recent Activity");
        actHeading.getStyle().set("margin", "0 0 0.75rem 0").set("color", "#1B5E36");
        activityCard.add(actHeading);

        List<ActivityLog> logs = farmer != null
                ? activityService.findRecentForUser(farmer.getEmail())
                : List.of();
        if (logs.isEmpty()) {
            activityCard.add(new Paragraph("Your recent crop, pest, and advisory lookups will appear here."));
        } else {
            for (ActivityLog log : logs) {
                Div row = new Div();
                row.getStyle()
                        .set("padding", "0.65rem 0")
                        .set("border-bottom", "1px solid #EEF3EF")
                        .set("cursor", log.getTargetRoute() != null ? "pointer" : "default");

                Span cat = new Span(log.getCategory());
                cat.addClassName("fc-badge");
                cat.getStyle().set("margin-right", "0.5rem");

                Span desc = new Span(log.getDescription());
                desc.getStyle().set("font-size", "0.9rem").set("color", "#26332A");

                Span time = new Span(" • " + TIME_FMT.format(log.getTimestamp()));
                time.getStyle().set("font-size", "0.8rem").set("color", "#5C6B61");

                row.add(cat, desc, time);
                if (log.getTargetRoute() != null && !log.getTargetRoute().isBlank()) {
                    row.addClickListener(e -> UI.getCurrent().navigate(log.getTargetRoute()));
                }
                activityCard.add(row);
            }
        }

        rightCol.add(recentAdvisoryCard, activityCard);
        grid.add(leftCol, rightCol);
        return grid;
    }

    private Paragraph profileLine(String label, String value) {
        Paragraph p = new Paragraph();
        p.getStyle().set("margin", "0.3rem 0").set("font-size", "0.92rem");
        Span l = new Span(label + ": ");
        l.getStyle().set("font-weight", "600").set("color", "#5C6B61");
        Span v = new Span(value);
        v.getStyle().set("color", "#26332A");
        p.add(l, v);
        return p;
    }
}
