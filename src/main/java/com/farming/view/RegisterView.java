package com.farming.view;

import com.farming.component.AgriVoiceFactory;
import com.farming.component.PublicNavbar;
import com.farming.security.SecurityService;
import com.farming.service.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

/**
 * Page 3: Farmer Registration Page connecting directly to UserService.
 */
@Route("register")
@PageTitle("Farmer Registration | FarmCare")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    private final UserService userService;

    public RegisterView(UserService userService, SecurityService securityService, AgriVoiceFactory agriVoiceFactory) {
        this.userService = userService;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7").set("min-height", "100vh");

        add(new PublicNavbar(securityService));

        Div container = new Div();
        container.addClassName("fc-container");
        container.getStyle().set("display", "flex").set("justify-content", "center").set("padding-top", "2.5rem");

        Div card = new Div();
        card.addClassName("fc-card");
        card.getStyle().set("width", "100%").set("max-width", "660px").set("padding", "2.25rem");

        Span badge = new Span("FARMER ONBOARDING");
        badge.addClassName("fc-badge");

        H2 title = new H2("Create Your FarmCare Account");
        title.getStyle().set("margin", "0.65rem 0 0.3rem 0").set("color", "#1B5E36");

        Paragraph sub = new Paragraph("Register to access crop advisories, save safety checklists, and explore organic solutions.");
        sub.getStyle().set("margin", "0 0 1.4rem 0").set("color", "#5C6B61");

        Div errorBanner = new Div();
        errorBanner.setVisible(false);
        errorBanner.getStyle()
                .set("background", "#FEF2F2")
                .set("border", "1px solid #FCA5A5")
                .set("color", "#991B1B")
                .set("padding", "0.75rem 1rem")
                .set("border-radius", "10px")
                .set("margin-bottom", "1rem");

        TextField fullName = new TextField("Full Name");
        fullName.setRequiredIndicatorVisible(true);
        fullName.setPlaceholder("e.g., Suresh Deshmukh");

        EmailField email = new EmailField("Email Address");
        email.setRequiredIndicatorVisible(true);
        email.setPlaceholder("name@example.com");

        TextField mobile = new TextField("Mobile Number");
        mobile.setRequiredIndicatorVisible(true);
        mobile.setPlaceholder("+91 98765 43210");

        TextField location = new TextField("Location / Village / District");
        location.setRequiredIndicatorVisible(true);
        location.setPlaceholder("e.g., Nashik District");

        ComboBox<String> state = new ComboBox<>("State");
        state.setItems(List.of(
                "Andhra Pradesh", "Bihar", "Gujarat", "Haryana", "Karnataka",
                "Kerala", "Madhya Pradesh", "Maharashtra", "Punjab",
                "Rajasthan", "Tamil Nadu", "Telangana", "Uttar Pradesh", "West Bengal", "Other"
        ));
        state.setAllowCustomValue(true);
        state.addCustomValueSetListener(e -> state.setValue(e.getDetail()));
        state.setRequiredIndicatorVisible(true);

        PasswordField password = new PasswordField("Password");
        password.setRequiredIndicatorVisible(true);
        password.setRevealButtonVisible(true);
        password.setHelperText("Minimum 6 characters");

        PasswordField confirmPassword = new PasswordField("Confirm Password");
        confirmPassword.setRequiredIndicatorVisible(true);
        confirmPassword.setRevealButtonVisible(true);

        FormLayout form = new FormLayout(fullName, email, mobile, location, state, password, confirmPassword);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("520px", 2)
        );
        form.setColspan(fullName, 2);

        Button registerBtn = new Button("Register Farmer Account", VaadinIcon.USER_CHECK.create(), e -> {
            errorBanner.setVisible(false);
            String validationError = validate(fullName, email, mobile, location, state, password, confirmPassword);
            if (validationError != null) {
                errorBanner.setText(validationError);
                errorBanner.setVisible(true);
                return;
            }
            try {
                userService.registerFarmer(
                        fullName.getValue(),
                        email.getValue(),
                        mobile.getValue(),
                        password.getValue(),
                        location.getValue(),
                        state.getValue()
                );
                Notification.show("Registration successful! You can now sign in.", 3500, Notification.Position.TOP_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                UI.getCurrent().navigate(LoginView.class);
            } catch (IllegalArgumentException ex) {
                errorBanner.setText(ex.getMessage());
                errorBanner.setVisible(true);
            }
        });
        registerBtn.setWidthFull();
        registerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        registerBtn.addClassName("fc-btn-primary");
        registerBtn.getStyle().set("margin-top", "1.25rem");

        HorizontalLayout loginRow = new HorizontalLayout();
        loginRow.setWidthFull();
        loginRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        loginRow.setAlignItems(FlexComponent.Alignment.CENTER);
        loginRow.getStyle().set("margin-top", "1.2rem").set("font-size", "0.92rem");

        Span already = new Span("Already registered?");
        Button loginLink = new Button("Sign in here", e -> UI.getCurrent().navigate(LoginView.class));
        loginLink.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        loginLink.getStyle().set("color", "#1B5E36").set("font-weight", "600");
        loginRow.add(already, loginLink);

        card.add(badge, title, sub, errorBanner, form, registerBtn, loginRow);
        container.add(card);
        add(container, agriVoiceFactory.createWidget());
    }

    private String validate(TextField fullName, EmailField email, TextField mobile,
                            TextField location, ComboBox<String> state,
                            PasswordField password, PasswordField confirmPassword) {
        if (fullName.isEmpty() || fullName.getValue().trim().length() < 2) {
            return "Please enter your full name.";
        }
        if (email.isEmpty() || email.isInvalid()) {
            return "Please enter a valid email address.";
        }
        if (mobile.isEmpty() || mobile.getValue().trim().length() < 8) {
            return "Please enter a valid mobile number.";
        }
        if (location.isEmpty()) {
            return "Please enter your village, town, or district.";
        }
        if (state.isEmpty()) {
            return "Please select or enter your state.";
        }
        if (password.isEmpty() || password.getValue().length() < 6) {
            return "Password must be at least 6 characters long.";
        }
        if (!password.getValue().equals(confirmPassword.getValue())) {
            return "Password and Confirm Password do not match.";
        }
        return null;
    }
}
