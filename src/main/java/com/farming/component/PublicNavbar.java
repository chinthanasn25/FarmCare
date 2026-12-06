package com.farming.component;

import com.farming.security.SecurityService;
import com.farming.view.*;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/**
 * Reusable top navigation bar for public landing, login, and registration pages.
 */
public class PublicNavbar extends Header {

    public PublicNavbar(SecurityService securityService) {
        addClassName("fc-navbar");

        Div inner = new Div();
        inner.addClassName("fc-navbar-inner");

        BrandLogo logo = new BrandLogo();
        logo.addClickListener(e -> UI.getCurrent().navigate(HomeView.class));

        Div links = new Div();
        links.addClassName("fc-nav-links");
        links.add(
                createSectionLink("Home", ""),
                createSectionLink("About", "#about"),
                createSectionLink("Features", "#features"),
                createRouteLink("Organic Farming", OrganicSolutionsView.class),
                createSectionLink("Contact", "#contact")
        );

        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        if (securityService != null && securityService.isLoggedIn()) {
            Button dashboardBtn = new Button("Dashboard", VaadinIcon.DASHBOARD.create(),
                    e -> UI.getCurrent().navigate(FarmerDashboardView.class));
            dashboardBtn.addClassName("fc-btn-primary");
            dashboardBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

            Button logoutBtn = new Button("Logout", VaadinIcon.SIGN_OUT.create(),
                    e -> securityService.logout());
            logoutBtn.addClassName("fc-btn-secondary");

            actions.add(dashboardBtn, logoutBtn);
        } else {
            Button loginBtn = new Button("Login", e -> UI.getCurrent().navigate(LoginView.class));
            loginBtn.addClassName("fc-btn-secondary");

            Button registerBtn = new Button("Register", e -> UI.getCurrent().navigate(RegisterView.class));
            registerBtn.addClassName("fc-btn-primary");
            registerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

            actions.add(loginBtn, registerBtn);
        }

        inner.add(logo, links, actions);
        add(inner);
    }

    private Anchor createSectionLink(String text, String hash) {
        Anchor anchor = new Anchor(hash.isEmpty() ? "/" : "/" + hash, text);
        anchor.addClassName("fc-nav-link");
        return anchor;
    }

    private Anchor createRouteLink(String text, Class<? extends com.vaadin.flow.component.Component> routeClass) {
        Anchor anchor = new Anchor("#", text);
        anchor.addClassName("fc-nav-link");
        anchor.getElement().addEventListener("click", e -> UI.getCurrent().navigate(routeClass))
                .addEventData("event.preventDefault()");
        return anchor;
    }
}
