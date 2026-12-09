package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.PageHeader;
import com.farming.entity.PesticideAdvisory;
import com.farming.entity.PlantScanRecord;
import com.farming.entity.UserAccount;
import com.farming.security.SecurityService;
import com.farming.service.PlantDoctorService;
import com.farming.service.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/**
 * Page 10: Farmer Profile with profile editing, saved advisories management, and session logout.
 */
@Route(value = "profile", layout = MainAppLayout.class)
@PageTitle("Farmer Profile | FarmCare")
@PermitAll
public class ProfileView extends VerticalLayout {

    private static final DateTimeFormatter SCAN_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final SecurityService securityService;
    private final UserService userService;
    private final PlantDoctorService plantDoctorService;
    private final Div container = new Div();

    public ProfileView(SecurityService securityService, UserService userService, PlantDoctorService plantDoctorService) {
        this.securityService = securityService;
        this.userService = userService;
        this.plantDoctorService = plantDoctorService;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        container.addClassName("fc-container");
        add(container);

        renderContent();
    }

    private void renderContent() {
        container.removeAll();
        UserAccount user = securityService.getCurrentAccount().orElse(null);
        if (user == null) {
            UI.getCurrent().navigate(LoginView.class);
            return;
        }

        PageHeader header = new PageHeader(
                "FARMER ACCOUNT",
                "My Profile & Saved Advisories",
                "Manage your contact details, farm location, and bookmarked pesticide safety advisories."
        );

        Div grid = new Div();
        grid.addClassName("fc-grid-2");
        grid.getStyle().set("margin-top", "1.5rem");

        grid.add(buildDetailsCard(user), buildSavedAdvisoriesCard(user));
        Div scansCard = buildSavedScansCard(user);
        scansCard.getStyle().set("margin-top", "1.5rem");
        container.add(header, grid, scansCard);
    }

    private Div buildSavedScansCard(UserAccount user) {
        Div card = new Div();
        card.addClassName("fc-card");

        HorizontalLayout head = new HorizontalLayout();
        head.setWidthFull();
        head.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        head.setAlignItems(FlexComponent.Alignment.CENTER);
        head.getStyle().set("margin-bottom", "1rem").set("flex-wrap", "wrap").set("gap", "0.5rem");

        H3 heading = new H3("Saved AI Plant Doctor Scans");
        heading.getStyle().set("margin", "0").set("color", "#1B5E36");
        Button scanBtn = new Button("Open AI Plant Doctor", VaadinIcon.CAMERA.create(),
                e -> UI.getCurrent().navigate(PlantDoctorView.class));
        scanBtn.addClassName("fc-btn-secondary");
        head.add(heading, scanBtn);
        card.add(head);

        List<PlantScanRecord> savedScans = plantDoctorService.findSavedForUser(user.getId());
        if (savedScans.isEmpty()) {
            Paragraph empty = new Paragraph("You have not saved any AI Plant Doctor scan results yet.");
            empty.getStyle().set("color", "#5C6B61").set("margin", "0");
            card.add(empty);
            return card;
        }

        for (PlantScanRecord scan : savedScans) {
            Div item = new Div();
            item.getStyle()
                    .set("background", "#F7FAF7")
                    .set("border", "1px solid #DCE7DF")
                    .set("border-radius", "12px")
                    .set("padding", "0.9rem")
                    .set("margin-bottom", "0.75rem");

            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.getStyle().set("flex-wrap", "wrap").set("gap", "0.5rem");

            VerticalLayout info = new VerticalLayout();
            info.setPadding(false);
            info.setSpacing(false);
            Span title = new Span(scan.getDetectedCrop() + " — " + scan.getSuspectedCondition());
            title.getStyle().set("font-weight", "700").set("color", "#1B5E36");
            Span meta = new Span(SCAN_FMT.format(scan.getCreatedAt()) + " • " + scan.getHealthStatus());
            meta.getStyle().set("font-size", "0.82rem").set("color", "#5C6B61");
            info.add(title, meta);

            HorizontalLayout btns = new HorizontalLayout();
            Button openBtn = new Button("View in Plant Doctor", e -> UI.getCurrent().navigate(PlantDoctorView.class));
            openBtn.addClassName("fc-btn-secondary");
            Button delBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                plantDoctorService.deleteScan(scan.getId(), user.getId());
                Notification.show("Saved scan removed.", 2500, Notification.Position.TOP_END);
                renderContent();
            });
            delBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            btns.add(openBtn, delBtn);

            row.add(info, btns);
            item.add(row);
            card.add(item);
        }
        return card;
    }

    private Div buildDetailsCard(UserAccount user) {
        Div card = new Div();
        card.addClassName("fc-card");

        H3 heading = new H3("Farmer Details");
        heading.getStyle().set("margin", "0 0 1rem 0").set("color", "#1B5E36");

        card.add(
                heading,
                detailRow("Full Name", user.getFullName()),
                detailRow("Email Address", user.getEmail()),
                detailRow("Mobile Number", user.getMobileNumber()),
                detailRow("Location", user.getLocation() != null && !user.getLocation().isBlank() ? user.getLocation() : "Not set"),
                detailRow("State", user.getState() != null && !user.getState().isBlank() ? user.getState() : "Not set"),
                detailRow("Account Role", user.getRole().name())
        );

        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.getStyle().set("margin-top", "1.25rem").set("flex-wrap", "wrap");

        Button editBtn = new Button("Edit Profile", VaadinIcon.EDIT.create(), e -> openEditDialog(user));
        editBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        editBtn.addClassName("fc-btn-primary");

        Button logoutBtn = new Button("Logout", VaadinIcon.SIGN_OUT.create(), e -> securityService.logout());
        logoutBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        actions.add(editBtn, logoutBtn);
        card.add(actions);
        return card;
    }

    private Div buildSavedAdvisoriesCard(UserAccount user) {
        Div card = new Div();
        card.addClassName("fc-card");

        H3 heading = new H3("Saved Advisories");
        heading.getStyle().set("margin", "0 0 1rem 0").set("color", "#1B5E36");
        card.add(heading);

        Set<PesticideAdvisory> saved = user.getSavedAdvisories();
        if (saved == null || saved.isEmpty()) {
            Paragraph empty = new Paragraph("You have not bookmarked any pesticide advisories yet.");
            empty.getStyle().set("color", "#5C6B61");
            Button browseBtn = new Button("Browse Pesticide Advisories", VaadinIcon.SHIELD.create(),
                    e -> UI.getCurrent().navigate(AdvisoryView.class));
            browseBtn.addClassName("fc-btn-secondary");
            card.add(empty, browseBtn);
            return card;
        }

        for (PesticideAdvisory adv : saved) {
            Div item = new Div();
            item.getStyle()
                    .set("background", "#F7FAF7")
                    .set("border", "1px solid #DCE7DF")
                    .set("border-radius", "12px")
                    .set("padding", "0.9rem")
                    .set("margin-bottom", "0.75rem");

            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.getStyle().set("flex-wrap", "wrap").set("gap", "0.5rem");

            VerticalLayout info = new VerticalLayout();
            info.setPadding(false);
            info.setSpacing(false);
            Span title = new Span(adv.getCrop().getName() + " — " + adv.getPest().getName());
            title.getStyle().set("font-weight", "700").set("color", "#1B5E36");
            Span status = new Span(adv.getDataStatusLabel());
            status.getStyle().set("font-size", "0.8rem").set("color", "#92400E");
            info.add(title, status);

            HorizontalLayout btns = new HorizontalLayout();
            Button openBtn = new Button("Open", e -> UI.getCurrent().navigate(AdvisoryView.class));
            openBtn.addClassName("fc-btn-secondary");

            Button removeBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                userService.toggleSavedAdvisory(user.getId(), adv);
                Notification.show("Removed from saved advisories.", 2500, Notification.Position.TOP_END);
                renderContent();
            });
            removeBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            btns.add(openBtn, removeBtn);

            row.add(info, btns);
            item.add(row);
            card.add(item);
        }
        return card;
    }

    private void openEditDialog(UserAccount user) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit Farmer Profile");
        dialog.setWidth("min(520px, 95vw)");

        TextField nameField = new TextField("Full Name");
        nameField.setValue(user.getFullName());
        nameField.setRequiredIndicatorVisible(true);

        TextField mobileField = new TextField("Mobile Number");
        mobileField.setValue(user.getMobileNumber());
        mobileField.setRequiredIndicatorVisible(true);

        TextField locationField = new TextField("Location");
        locationField.setValue(user.getLocation() != null ? user.getLocation() : "");

        TextField stateField = new TextField("State");
        stateField.setValue(user.getState() != null ? user.getState() : "");

        FormLayout form = new FormLayout(nameField, mobileField, locationField, stateField);
        dialog.add(form);

        Button saveBtn = new Button("Save Changes", e -> {
            if (nameField.isEmpty() || mobileField.isEmpty()) {
                Notification.show("Name and Mobile Number are required.", 3000, Notification.Position.TOP_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            userService.updateProfile(
                    user.getId(),
                    nameField.getValue(),
                    mobileField.getValue(),
                    locationField.getValue(),
                    stateField.getValue()
            );
            dialog.close();
            Notification.show("Profile updated successfully.", 2500, Notification.Position.TOP_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            renderContent();
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveBtn.addClassName("fc-btn-primary");

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        dialog.getFooter().add(cancelBtn, saveBtn);
        dialog.open();
    }

    private Div detailRow(String label, String value) {
        Div row = new Div();
        row.getStyle()
                .set("display", "flex")
                .set("justify-content", "space-between")
                .set("padding", "0.6rem 0")
                .set("border-bottom", "1px solid #EEF3EF")
                .set("gap", "1rem");
        Span l = new Span(label);
        l.getStyle().set("color", "#5C6B61").set("font-weight", "600").set("font-size", "0.9rem");
        Span v = new Span(value);
        v.getStyle().set("color", "#26332A").set("font-weight", "500").set("font-size", "0.92rem");
        row.add(l, v);
        return row;
    }
}
