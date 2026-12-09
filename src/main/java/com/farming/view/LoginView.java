package com.farming.view;

import com.farming.component.AgriVoiceFactory;
import com.farming.component.PublicNavbar;
import com.farming.entity.Role;
import com.farming.entity.UserAccount;
import com.farming.security.SecurityService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Page 2: Farmer & Admin Login Page with validation, password visibility toggle, and demo helper.
 */
@Route("login")
@PageTitle("Login | FarmCare")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final SecurityService securityService;

    public LoginView(SecurityService securityService, AgriVoiceFactory agriVoiceFactory) {
        this.securityService = securityService;
        setPadding(false);
        setSpacing(false);
        setWidthFull();

        add(new PublicNavbar(securityService));

        Div wrapper = new Div();
        wrapper.addClassName("fc-auth-wrapper");
        wrapper.setWidthFull();

        wrapper.add(buildVisualPanel(), buildLoginCard());
        add(wrapper, agriVoiceFactory.createWidget());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (securityService.isLoggedIn()) {
            event.forwardTo(securityService.isAdmin() ? AdminDashboardView.class : FarmerDashboardView.class);
        }
    }

    private Div buildVisualPanel() {
        Div visual = new Div();
        visual.addClassName("fc-auth-visual");

        Div top = new Div();
        Span pill = new Span("VERIFIED AGRI-TECH PLATFORM");
        pill.getStyle()
                .set("background", "rgba(255,255,255,0.16)")
                .set("padding", "0.38rem 0.85rem")
                .set("border-radius", "999px")
                .set("font-size", "0.8rem")
                .set("font-weight", "600");

        H2 headline = new H2("Welcome Back to Smarter, Safer Farming");
        headline.getStyle().set("color", "#FFFFFF").set("font-size", "2rem").set("margin", "1.2rem 0 0.75rem 0");

        Paragraph copy = new Paragraph(
                "Access crop profiles, pest diagnostics, label-compliant pesticide safety checklists, " +
                "and organic farming practices tailored for sustainable agriculture."
        );
        copy.getStyle().set("color", "rgba(255,255,255,0.9)").set("line-height", "1.65");
        top.add(pill, headline, copy);

        Div quoteBox = new Div();
        quoteBox.getStyle()
                .set("background", "rgba(255,255,255,0.12)")
                .set("border", "1px solid rgba(255,255,255,0.22)")
                .set("border-radius", "14px")
                .set("padding", "1.25rem");
        quoteBox.add(new Paragraph("Demo Accounts Ready: Farmer (farmer@farmcare.org / Farmer@123) or Admin (admin@farmcare.org / Admin@123)."));

        visual.add(top, quoteBox);
        return visual;
    }

    private Div buildLoginCard() {
        Div panel = new Div();
        panel.addClassName("fc-auth-panel");

        Div card = new Div();
        card.addClassName("fc-auth-card");

        H2 title = new H2("Sign in to FarmCare");
        title.getStyle().set("margin", "0 0 0.3rem 0").set("color", "#1B5E36");

        Paragraph sub = new Paragraph("Enter your registered email and password to continue.");
        sub.getStyle().set("margin", "0 0 1.4rem 0").set("color", "#5C6B61").set("font-size", "0.92rem");

        Div errorBox = new Div();
        errorBox.setVisible(false);
        errorBox.getStyle()
                .set("background", "#FEF2F2")
                .set("border", "1px solid #FCA5A5")
                .set("color", "#991B1B")
                .set("padding", "0.75rem 1rem")
                .set("border-radius", "10px")
                .set("margin-bottom", "1rem")
                .set("font-size", "0.9rem");

        EmailField emailField = new EmailField("Email Address");
        emailField.setWidthFull();
        emailField.setPlaceholder("farmer@farmcare.org");
        emailField.setRequiredIndicatorVisible(true);
        emailField.setErrorMessage("Please enter a valid email address.");

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidthFull();
        passwordField.setRevealButtonVisible(true);
        passwordField.setRequiredIndicatorVisible(true);
        passwordField.setPlaceholder("Enter your password");

        Checkbox rememberMe = new Checkbox("Remember me");

        Button forgotBtn = new Button("Forgot password?", e -> openForgotPasswordDialog());
        forgotBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        forgotBtn.getStyle().set("color", "#1B5E36").set("font-size", "0.88rem");

        HorizontalLayout optionsRow = new HorizontalLayout(rememberMe, forgotBtn);
        optionsRow.setWidthFull();
        optionsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        optionsRow.setAlignItems(FlexComponent.Alignment.CENTER);
        optionsRow.getStyle().set("margin", "0.4rem 0 1.1rem 0");

        Button loginBtn = new Button("Login", VaadinIcon.SIGN_IN.create(), e -> {
            errorBox.setVisible(false);
            if (emailField.isEmpty() || emailField.isInvalid() || passwordField.isEmpty()) {
                errorBox.setText("Please provide a valid email address and password.");
                errorBox.setVisible(true);
                return;
            }
            try {
                UserAccount account = securityService.authenticate(
                        emailField.getValue(),
                        passwordField.getValue(),
                        VaadinServletRequest.getCurrent().getHttpServletRequest()
                );
                Notification.show("Welcome back, " + account.getFullName() + "!", 3000, Notification.Position.TOP_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                if (account.getRole() == Role.ADMIN) {
                    UI.getCurrent().navigate(AdminDashboardView.class);
                } else {
                    UI.getCurrent().navigate(FarmerDashboardView.class);
                }
            } catch (Exception ex) {
                errorBox.setText("Invalid email or password. Please verify your credentials and try again.");
                errorBox.setVisible(true);
            }
        });
        loginBtn.setWidthFull();
        loginBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        loginBtn.addClassName("fc-btn-primary");

        HorizontalLayout demoRow = new HorizontalLayout();
        demoRow.setWidthFull();
        demoRow.setSpacing(true);
        demoRow.getStyle().set("margin-top", "0.85rem");
        Button fillFarmer = new Button("Demo Farmer", e -> {
            emailField.setValue("farmer@farmcare.org");
            passwordField.setValue("Farmer@123");
        });
        fillFarmer.addClassName("fc-btn-secondary");
        fillFarmer.setWidthFull();

        Button fillAdmin = new Button("Demo Admin", e -> {
            emailField.setValue("admin@farmcare.org");
            passwordField.setValue("Admin@123");
        });
        fillAdmin.addClassName("fc-btn-secondary");
        fillAdmin.setWidthFull();
        demoRow.add(fillFarmer, fillAdmin);

        HorizontalLayout registerRow = new HorizontalLayout();
        registerRow.setWidthFull();
        registerRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        registerRow.setAlignItems(FlexComponent.Alignment.CENTER);
        registerRow.getStyle().set("margin-top", "1.3rem").set("font-size", "0.92rem");

        Span prompt = new Span("New to FarmCare?");
        Button registerLink = new Button("Create Farmer Account", e -> UI.getCurrent().navigate(RegisterView.class));
        registerLink.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        registerLink.getStyle().set("color", "#1B5E36").set("font-weight", "600");
        registerRow.add(prompt, registerLink);

        card.add(title, sub, errorBox, emailField, passwordField, optionsRow, loginBtn, demoRow, registerRow);
        panel.add(card);
        return panel;
    }

    private void openForgotPasswordDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Password Assistance");
        VerticalLayout content = new VerticalLayout(
                new Paragraph("For security in this academic demonstration build, password resets are handled by the FarmCare administrator."),
                new Paragraph("Contact: support@farmcare-agritech.org or use the Demo Farmer button on the login card to explore immediately.")
        );
        content.setPadding(false);
        Button close = new Button("Close", e -> dialog.close());
        close.addClassName("fc-btn-primary");
        dialog.add(content);
        dialog.getFooter().add(close);
        dialog.open();
    }
}
