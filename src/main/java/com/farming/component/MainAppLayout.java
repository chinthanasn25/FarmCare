package com.farming.component;

import java.util.Optional;

import com.farming.entity.PlantScanRecord;
import com.farming.entity.UserAccount;
import com.farming.security.SecurityService;
import com.farming.view.AdminDashboardView;
import com.farming.view.AdvisoryView;
import com.farming.view.AwarenessView;
import com.farming.view.CropsView;
import com.farming.view.FarmerDashboardView;
import com.farming.view.HomeView;
import com.farming.view.LoginView;
import com.farming.view.OrganicSolutionsView;
import com.farming.view.PestsView;
import com.farming.view.PlantDoctorView;
import com.farming.view.ProfileView;
import com.farming.view.RegisterView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

/**
 * Responsive authenticated and application workspace layout with collapsible mobile drawer.
 */
public class MainAppLayout extends AppLayout {

    private final SecurityService securityService;
    private final AgriVoiceWidget agriVoiceWidget;

    public MainAppLayout(SecurityService securityService, AgriVoiceFactory agriVoiceFactory) {
        this.securityService = securityService;
        this.agriVoiceWidget = agriVoiceFactory.createWidget();
        setPrimarySection(Section.DRAWER);
        createHeader();
        createDrawer();
        getElement().appendChild(agriVoiceWidget.getElement());
    }

    public void openAgriVoiceWithScan(PlantScanRecord scan) {
        agriVoiceWidget.openWithScanContext(scan);
    }

    private void createHeader() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "#1B5E36");

        BrandLogo brand = new BrandLogo();
        brand.addClickListener(e -> UI.getCurrent().navigate(HomeView.class));

        HorizontalLayout left = new HorizontalLayout(toggle, brand);
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);

        HorizontalLayout right = new HorizontalLayout();
        right.setAlignItems(FlexComponent.Alignment.CENTER);
        right.setSpacing(true);

        Optional<UserAccount> accountOpt = securityService.getCurrentAccount();
        if (accountOpt.isPresent()) {
            UserAccount user = accountOpt.get();
            Span badge = new Span(user.getFullName() + " (" + user.getRole().name() + ")");
            badge.addClassName("fc-badge");

            Button profileBtn = new Button(VaadinIcon.USER.create(),
                    e -> UI.getCurrent().navigate(ProfileView.class));
            profileBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            profileBtn.getElement().setAttribute("aria-label", "Farmer Profile");

            Button logoutBtn = new Button("Logout", VaadinIcon.SIGN_OUT.create(),
                    e -> securityService.logout());
            logoutBtn.addClassName("fc-btn-secondary");

            right.add(badge, profileBtn, logoutBtn);
        } else {
            Button loginBtn = new Button("Login", e -> UI.getCurrent().navigate(LoginView.class));
            loginBtn.addClassName("fc-btn-secondary");
            Button registerBtn = new Button("Register", e -> UI.getCurrent().navigate(RegisterView.class));
            registerBtn.addClassName("fc-btn-primary");
            registerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            right.add(loginBtn, registerBtn);
        }

        HorizontalLayout headerBar = new HorizontalLayout(left, right);
        headerBar.setWidthFull();
        headerBar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        headerBar.setAlignItems(FlexComponent.Alignment.CENTER);
        headerBar.getStyle()
                .set("padding", "0.45rem 1.25rem")
                .set("background", "#FFFFFF")
                .set("border-bottom", "1px solid #DCE7DF");

        addToNavbar(headerBar);
    }

    private void createDrawer() {
        VerticalLayout drawer = new VerticalLayout();
        drawer.addClassName("fc-sidebar");
        drawer.setPadding(false);
        drawer.setSpacing(false);

        Span sectionMain = sectionLabel("FARMER WORKSPACE");
        drawer.add(sectionMain);

        if (securityService.isLoggedIn()) {
            drawer.add(navItem("Farmer Dashboard", VaadinIcon.DASHBOARD, FarmerDashboardView.class));
        } else {
            drawer.add(navItem("Home", VaadinIcon.HOME, HomeView.class));
        }

        drawer.add(
                navItem("AI Plant Doctor", VaadinIcon.CAMERA, PlantDoctorView.class),
                navItem("Pesticide Advisory", VaadinIcon.SHIELD, AdvisoryView.class),
                navItem("Crop Information", VaadinIcon.CHECK_CIRCLE, CropsView.class),
                navItem("Pest Information", VaadinIcon.BUG, PestsView.class),
                navItem("Organic Solutions", VaadinIcon.LIGHTBULB, OrganicSolutionsView.class),
                navItem("Farming Awareness", VaadinIcon.BOOK, AwarenessView.class)
        );

        if (securityService.isLoggedIn()) {
            drawer.add(
                    sectionLabel("ACCOUNT"),
                    navItem("Farmer Profile", VaadinIcon.USER_CARD, ProfileView.class)
            );
        }

        if (securityService.isAdmin()) {
            drawer.add(
                    sectionLabel("ADMINISTRATION"),
                    navItem("Admin Dashboard", VaadinIcon.COGS, AdminDashboardView.class)
            );
        }

        Div spacer = new Div();
        spacer.getStyle().set("flex-grow", "1");

        Div tipBox = new Div();
        tipBox.getStyle()
                .set("background", "#E8F5E9")
                .set("border-radius", "12px")
                .set("padding", "0.9rem")
                .set("margin", "1rem 0.25rem 0.25rem 0.25rem")
                .set("font-size", "0.82rem")
                .set("color", "#1B5E36");
        tipBox.add(new Span("Safety First: Always verify label instructions & Pre-Harvest Intervals before spraying."));

        drawer.add(spacer, tipBox);
        addToDrawer(drawer);
    }

    private Span sectionLabel(String text) {
        Span label = new Span(text);
        label.getStyle()
                .set("font-size", "0.72rem")
                .set("font-weight", "700")
                .set("letter-spacing", "0.06em")
                .set("color", "#5C6B61")
                .set("padding", "0.9rem 0.9rem 0.4rem 0.9rem");
        return label;
    }

    private RouterLink navItem(String text, VaadinIcon icon, Class<? extends Component> target) {
        RouterLink link = new RouterLink(target);
        link.addClassName("fc-sidenav-item");
        com.vaadin.flow.component.icon.Icon ic = icon.create();
        ic.setSize("18px");
        link.add(ic, new Span(text));
        return link;
    }
}
