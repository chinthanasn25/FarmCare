package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.PageHeader;
import com.farming.component.StatCard;
import com.farming.entity.*;
import com.farming.service.*;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.util.List;

/**
 * Page 11: Administrator Dashboard restricted to ADMIN role for full CRUD management
 * of Crops, Pests, Advisories, Organic Solutions, and Awareness Articles.
 */
@Route(value = "admin", layout = MainAppLayout.class)
@PageTitle("Admin Dashboard | FarmCare")
@RolesAllowed("ADMIN")
public class AdminDashboardView extends VerticalLayout {

    private final UserService userService;
    private final CropService cropService;
    private final PestService pestService;
    private final AdvisoryService advisoryService;
    private final OrganicSolutionService organicService;
    private final AwarenessArticleService articleService;

    private final Div statsRow = new Div();
    private final Div tabContent = new Div();
    private final Tabs tabs = new Tabs();

    private Tab cropsTab;
    private Tab pestsTab;
    private Tab advisoriesTab;
    private Tab organicTab;
    private Tab articlesTab;

    public AdminDashboardView(UserService userService,
                              CropService cropService,
                              PestService pestService,
                              AdvisoryService advisoryService,
                              OrganicSolutionService organicService,
                              AwarenessArticleService articleService) {
        this.userService = userService;
        this.cropService = cropService;
        this.pestService = pestService;
        this.advisoryService = advisoryService;
        this.organicService = organicService;
        this.articleService = articleService;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "ADMINISTRATION CONSOLE",
                "FarmCare Admin Management Dashboard",
                "Review platform metrics and manage crops, pests, verified pesticide advisories, organic guides, and awareness articles."
        );

        statsRow.addClassName("fc-grid-4");
        statsRow.getStyle().set("margin-top", "1.5rem");
        refreshStats();

        Div workspaceCard = new Div();
        workspaceCard.addClassName("fc-card");
        workspaceCard.getStyle().set("margin-top", "1.5rem");

        cropsTab = new Tab("Manage Crops");
        pestsTab = new Tab("Manage Pests");
        advisoriesTab = new Tab("Manage Advisories");
        organicTab = new Tab("Manage Organic Solutions");
        articlesTab = new Tab("Manage Awareness Articles");

        tabs.add(cropsTab, pestsTab, advisoriesTab, organicTab, articlesTab);
        tabs.setWidthFull();
        tabs.addSelectedChangeListener(e -> renderSelectedTab());

        tabContent.getStyle().set("margin-top", "1.25rem");
        workspaceCard.add(tabs, tabContent);

        container.add(header, statsRow, workspaceCard);
        add(container);

        renderSelectedTab();
    }

    private void refreshStats() {
        statsRow.removeAll();
        statsRow.add(
                new StatCard("Total Farmers", String.valueOf(userService.countFarmers()), "Registered accounts", VaadinIcon.USERS, null),
                new StatCard("Total Crops", String.valueOf(cropService.count()), "Active crop records", VaadinIcon.CHECK_CIRCLE, null),
                new StatCard("Total Pests", String.valueOf(pestService.count()), "Pest diagnostics", VaadinIcon.BUG, null),
                new StatCard("Total Advisories", String.valueOf(advisoryService.count()), "Safety guidance records", VaadinIcon.SHIELD, null)
        );
    }

    private void renderSelectedTab() {
        tabContent.removeAll();
        Tab selected = tabs.getSelectedTab();
        if (selected == cropsTab) {
            tabContent.add(buildCropsManager());
        } else if (selected == pestsTab) {
            tabContent.add(buildPestsManager());
        } else if (selected == advisoriesTab) {
            tabContent.add(buildAdvisoriesManager());
        } else if (selected == organicTab) {
            tabContent.add(buildOrganicManager());
        } else if (selected == articlesTab) {
            tabContent.add(buildArticlesManager());
        }
    }

    // --- 1. Crops Manager ---
    private Component buildCropsManager() {
        Grid<Crop> grid = createStyledGrid();
        grid.addColumn(Crop::getName).setHeader("Crop").setSortable(true).setAutoWidth(true);
        grid.addColumn(Crop::getCategory).setHeader("Category").setSortable(true).setAutoWidth(true);
        grid.addColumn(Crop::getGrowingSeason).setHeader("Season").setAutoWidth(true);

        TextField search = createSearchField("Search crops...");
        Runnable reload = () -> grid.setItems(cropService.search(search.getValue(), "All Categories"));
        search.addValueChangeListener(e -> reload.run());

        grid.addComponentColumn(crop -> rowActions(
                () -> openInfoDialog(crop.getName(), crop.getDescription() + "\n\nGuide: " + crop.getGrowingGuide()),
                () -> openCropForm(crop, reload),
                () -> confirmDelete("Delete crop '" + crop.getName() + "'?", () -> {
                    try {
                        cropService.deleteById(crop.getId());
                        reload.run();
                        refreshStats();
                        notifySuccess("Crop deleted.");
                    } catch (Exception ex) {
                        notifyError("Cannot delete a crop that still has linked pests or advisories.");
                    }
                })
        )).setHeader("Actions").setAutoWidth(true);

        reload.run();
        return wrapManager(search, "Add Crop", () -> openCropForm(new Crop(), reload), grid);
    }

    private void openCropForm(Crop crop, Runnable onSave) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(crop.getId() == null ? "Add New Crop" : "Edit Crop");
        dialog.setWidth("min(620px, 95vw)");

        TextField name = new TextField("Crop Name");
        name.setValue(nonNull(crop.getName()));
        name.setRequiredIndicatorVisible(true);

        TextField category = new TextField("Category");
        category.setValue(nonNull(crop.getCategory()));
        category.setPlaceholder("Cereal, Vegetable, Cash Crop...");

        TextField season = new TextField("Growing Season");
        season.setValue(nonNull(crop.getGrowingSeason()));

        TextField soil = new TextField("Soil Type");
        soil.setValue(nonNull(crop.getSoilType()));

        TextField climate = new TextField("Climate Info");
        climate.setValue(nonNull(crop.getClimateInfo()));

        TextField water = new TextField("Water Requirement");
        water.setValue(nonNull(crop.getWaterRequirement()));

        TextField imageUrl = new TextField("Image URL");
        imageUrl.setValue(nonNull(crop.getImageUrl()));

        TextArea description = new TextArea("Description");
        description.setValue(nonNull(crop.getDescription()));

        TextArea guide = new TextArea("Growing Guide");
        guide.setValue(nonNull(crop.getGrowingGuide()));

        FormLayout form = new FormLayout(name, category, season, soil, climate, water, imageUrl, description, guide);
        form.setColspan(imageUrl, 2);
        form.setColspan(description, 2);
        form.setColspan(guide, 2);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            if (name.isEmpty() || category.isEmpty() || description.isEmpty()) {
                notifyError("Crop Name, Category, and Description are required.");
                return;
            }
            crop.setName(name.getValue().trim());
            crop.setCategory(category.getValue().trim());
            crop.setGrowingSeason(season.getValue().trim());
            crop.setSoilType(soil.getValue().trim());
            crop.setClimateInfo(climate.getValue().trim());
            crop.setWaterRequirement(water.getValue().trim());
            crop.setImageUrl(imageUrl.getValue().trim());
            crop.setDescription(description.getValue().trim());
            crop.setGrowingGuide(guide.getValue().trim());
            cropService.save(crop);
            dialog.close();
            onSave.run();
            refreshStats();
            notifySuccess("Crop saved.");
        });
        save.addClassName("fc-btn-primary");
        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), save);
        dialog.open();
    }

    // --- 2. Pests Manager ---
    private Component buildPestsManager() {
        Grid<Pest> grid = createStyledGrid();
        grid.addColumn(Pest::getName).setHeader("Pest Name").setSortable(true).setAutoWidth(true);
        grid.addColumn(p -> p.getAffectedCrop() != null ? p.getAffectedCrop().getName() : "-").setHeader("Crop").setAutoWidth(true);
        grid.addColumn(Pest::getRiskLevel).setHeader("Risk").setAutoWidth(true);

        TextField search = createSearchField("Search pests...");
        Runnable reload = () -> grid.setItems(pestService.search(search.getValue(), null));
        search.addValueChangeListener(e -> reload.run());

        grid.addComponentColumn(pest -> rowActions(
                () -> openInfoDialog(pest.getName(), "Symptoms:\n" + pest.getSymptoms() + "\n\nPrevention:\n" + pest.getPreventionMethods()),
                () -> openPestForm(pest, reload),
                () -> confirmDelete("Delete pest '" + pest.getName() + "'?", () -> {
                    try {
                        pestService.deleteById(pest.getId());
                        reload.run();
                        refreshStats();
                        notifySuccess("Pest deleted.");
                    } catch (Exception ex) {
                        notifyError("Cannot delete a pest linked to existing advisories.");
                    }
                })
        )).setHeader("Actions").setAutoWidth(true);

        reload.run();
        return wrapManager(search, "Add Pest", () -> openPestForm(new Pest(), reload), grid);
    }

    private void openPestForm(Pest pest, Runnable onSave) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(pest.getId() == null ? "Add New Pest" : "Edit Pest");
        dialog.setWidth("min(640px, 95vw)");

        TextField name = new TextField("Pest Name");
        name.setValue(nonNull(pest.getName()));

        TextField sciName = new TextField("Scientific Name");
        sciName.setValue(nonNull(pest.getScientificName()));

        ComboBox<Crop> crop = new ComboBox<>("Affected Crop");
        crop.setItems(cropService.findAll());
        crop.setItemLabelGenerator(Crop::getName);
        crop.setValue(pest.getAffectedCrop());

        ComboBox<String> risk = new ComboBox<>("Risk Level");
        risk.setItems("Low", "Moderate", "High");
        risk.setValue(pest.getRiskLevel() != null ? pest.getRiskLevel() : "Moderate");

        TextField imageUrl = new TextField("Image URL");
        imageUrl.setValue(nonNull(pest.getImageUrl()));

        TextArea symptoms = new TextArea("Symptoms");
        symptoms.setValue(nonNull(pest.getSymptoms()));

        TextArea damage = new TextArea("Damage Information");
        damage.setValue(nonNull(pest.getDamageInfo()));

        TextArea prevention = new TextArea("Prevention Methods");
        prevention.setValue(nonNull(pest.getPreventionMethods()));

        FormLayout form = new FormLayout(name, sciName, crop, risk, imageUrl, symptoms, damage, prevention);
        form.setColspan(imageUrl, 2);
        form.setColspan(symptoms, 2);
        form.setColspan(damage, 2);
        form.setColspan(prevention, 2);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            if (name.isEmpty() || crop.isEmpty() || symptoms.isEmpty()) {
                notifyError("Pest Name, Affected Crop, and Symptoms are required.");
                return;
            }
            pest.setName(name.getValue().trim());
            pest.setScientificName(sciName.getValue().trim());
            pest.setAffectedCrop(crop.getValue());
            pest.setRiskLevel(risk.getValue());
            pest.setImageUrl(imageUrl.getValue().trim());
            pest.setSymptoms(symptoms.getValue().trim());
            pest.setDamageInfo(damage.getValue().trim());
            pest.setPreventionMethods(prevention.getValue().trim());
            pestService.save(pest);
            dialog.close();
            onSave.run();
            refreshStats();
            notifySuccess("Pest saved.");
        });
        save.addClassName("fc-btn-primary");
        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), save);
        dialog.open();
    }

    // --- 3. Advisories Manager ---
    private Component buildAdvisoriesManager() {
        Grid<PesticideAdvisory> grid = createStyledGrid();
        grid.addColumn(a -> a.getCrop() != null ? a.getCrop().getName() : "-").setHeader("Crop").setSortable(true).setAutoWidth(true);
        grid.addColumn(a -> a.getPest() != null ? a.getPest().getName() : "-").setHeader("Pest").setSortable(true).setAutoWidth(true);
        grid.addColumn(a -> a.isVerifiedRecord() ? "Verified" : "Demo Placeholder").setHeader("Status").setAutoWidth(true);

        TextField search = createSearchField("Filter advisories by crop or pest...");
        Runnable reload = () -> {
            String term = search.getValue() == null ? "" : search.getValue().trim().toLowerCase();
            List<PesticideAdvisory> items = advisoryService.findAll().stream()
                    .filter(a -> term.isEmpty()
                            || a.getCrop().getName().toLowerCase().contains(term)
                            || a.getPest().getName().toLowerCase().contains(term))
                    .toList();
            grid.setItems(items);
        };
        search.addValueChangeListener(e -> reload.run());

        grid.addComponentColumn(adv -> rowActions(
                () -> openInfoDialog(adv.getCrop().getName() + " — " + adv.getPest().getName(),
                        "Status: " + adv.getDataStatusLabel() + "\n\nProduct Info:\n" + adv.getRegisteredProductInfo() +
                        "\n\nLabel Instructions:\n" + adv.getProductLabelInstructions() +
                        "\n\nWaiting Period:\n" + adv.getWaitingPeriodInfo()),
                () -> openAdvisoryForm(adv, reload),
                () -> confirmDelete("Delete this advisory record?", () -> {
                    advisoryService.deleteById(adv.getId());
                    reload.run();
                    refreshStats();
                    notifySuccess("Advisory deleted.");
                })
        )).setHeader("Actions").setAutoWidth(true);

        reload.run();
        return wrapManager(search, "Add Advisory", () -> openAdvisoryForm(new PesticideAdvisory(), reload), grid);
    }

    private void openAdvisoryForm(PesticideAdvisory adv, Runnable onSave) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(adv.getId() == null ? "Add Advisory Record" : "Edit Advisory Record");
        dialog.setWidth("min(700px, 95vw)");

        ComboBox<Crop> crop = new ComboBox<>("Crop");
        crop.setItems(cropService.findAll());
        crop.setItemLabelGenerator(Crop::getName);
        crop.setValue(adv.getCrop());

        ComboBox<Pest> pest = new ComboBox<>("Pest");
        pest.setItems(pestService.findAll());
        pest.setItemLabelGenerator(Pest::getName);
        pest.setValue(adv.getPest());

        crop.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pest.setItems(pestService.findByCropId(e.getValue().getId()));
            } else {
                pest.setItems(pestService.findAll());
            }
        });

        Checkbox verified = new Checkbox("Verified Official Record");
        verified.setValue(adv.isVerifiedRecord());

        TextField statusLabel = new TextField("Data Status Label");
        statusLabel.setValue(adv.getDataStatusLabel() != null ? adv.getDataStatusLabel() : "DEMO / UNVERIFIED — Educational Placeholder Only");

        TextArea productInfo = new TextArea("Registered Product Information");
        productInfo.setValue(nonNull(adv.getRegisteredProductInfo()));

        TextArea labelInstr = new TextArea("Product-Label Instructions");
        labelInstr.setValue(nonNull(adv.getProductLabelInstructions()));

        TextArea safety = new TextArea("Safety Precautions");
        safety.setValue(nonNull(adv.getSafetyPrecautions()));

        TextArea ppe = new TextArea("Protective Equipment (PPE)");
        ppe.setValue(nonNull(adv.getProtectiveEquipment()));

        TextArea storage = new TextArea("Storage & Disposal Guidance");
        storage.setValue(nonNull(adv.getStorageDisposalGuidance()));

        TextArea waiting = new TextArea("Waiting Period Information (PHI / REI)");
        waiting.setValue(nonNull(adv.getWaitingPeriodInfo()));

        FormLayout form = new FormLayout(crop, pest, verified, statusLabel, productInfo, labelInstr, safety, ppe, storage, waiting);
        form.setColspan(productInfo, 2);
        form.setColspan(labelInstr, 2);
        form.setColspan(safety, 2);
        form.setColspan(ppe, 2);
        form.setColspan(storage, 2);
        form.setColspan(waiting, 2);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            if (crop.isEmpty() || pest.isEmpty() || productInfo.isEmpty() || safety.isEmpty()) {
                notifyError("Crop, Pest, Product Information, and Safety Precautions are required.");
                return;
            }
            adv.setCrop(crop.getValue());
            adv.setPest(pest.getValue());
            adv.setVerifiedRecord(verified.getValue());
            adv.setDataStatusLabel(statusLabel.getValue().trim());
            adv.setRegisteredProductInfo(productInfo.getValue().trim());
            adv.setApplicableCropAndPest(crop.getValue().getName() + " — " + pest.getValue().getName());
            adv.setProductLabelInstructions(labelInstr.getValue().trim());
            adv.setSafetyPrecautions(safety.getValue().trim());
            adv.setProtectiveEquipment(ppe.getValue().trim());
            adv.setStorageDisposalGuidance(storage.getValue().trim());
            adv.setWaitingPeriodInfo(waiting.getValue().trim());
            adv.setUpdatedDate(LocalDate.now());
            advisoryService.save(adv);
            dialog.close();
            onSave.run();
            refreshStats();
            notifySuccess("Advisory saved.");
        });
        save.addClassName("fc-btn-primary");
        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), save);
        dialog.open();
    }

    // --- 4. Organic Solutions Manager ---
    private Component buildOrganicManager() {
        Grid<OrganicSolution> grid = createStyledGrid();
        grid.addColumn(OrganicSolution::getTitle).setHeader("Title").setSortable(true).setAutoWidth(true);
        grid.addColumn(OrganicSolution::getCategory).setHeader("Category").setSortable(true).setAutoWidth(true);

        TextField search = createSearchField("Search organic solutions...");
        Runnable reload = () -> grid.setItems(organicService.search(search.getValue(), "All Categories"));
        search.addValueChangeListener(e -> reload.run());

        grid.addComponentColumn(sol -> rowActions(
                () -> openInfoDialog(sol.getTitle(), sol.getSummary() + "\n\nSteps:\n" + sol.getImplementationSteps()),
                () -> openOrganicForm(sol, reload),
                () -> confirmDelete("Delete organic solution '" + sol.getTitle() + "'?", () -> {
                    organicService.deleteById(sol.getId());
                    reload.run();
                    notifySuccess("Organic solution deleted.");
                })
        )).setHeader("Actions").setAutoWidth(true);

        reload.run();
        return wrapManager(search, "Add Organic Solution", () -> openOrganicForm(new OrganicSolution(), reload), grid);
    }

    private void openOrganicForm(OrganicSolution sol, Runnable onSave) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(sol.getId() == null ? "Add Organic Solution" : "Edit Organic Solution");
        dialog.setWidth("min(620px, 95vw)");

        TextField title = new TextField("Title");
        title.setValue(nonNull(sol.getTitle()));

        ComboBox<String> category = new ComboBox<>("Category");
        category.setItems(
                "Neem-based pest management", "Composting", "Crop rotation",
                "Intercropping", "Biological pest control", "Natural pest prevention", "Soil health management"
        );
        category.setValue(sol.getCategory());

        TextField imageUrl = new TextField("Image URL");
        imageUrl.setValue(nonNull(sol.getImageUrl()));

        TextArea summary = new TextArea("Summary");
        summary.setValue(nonNull(sol.getSummary()));

        TextArea steps = new TextArea("Implementation Steps");
        steps.setValue(nonNull(sol.getImplementationSteps()));

        TextArea benefits = new TextArea("Benefits");
        benefits.setValue(nonNull(sol.getBenefits()));

        FormLayout form = new FormLayout(title, category, imageUrl, summary, steps, benefits);
        form.setColspan(imageUrl, 2);
        form.setColspan(summary, 2);
        form.setColspan(steps, 2);
        form.setColspan(benefits, 2);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            if (title.isEmpty() || category.isEmpty() || summary.isEmpty() || steps.isEmpty()) {
                notifyError("Title, Category, Summary, and Steps are required.");
                return;
            }
            sol.setTitle(title.getValue().trim());
            sol.setCategory(category.getValue());
            sol.setImageUrl(imageUrl.getValue().trim());
            sol.setSummary(summary.getValue().trim());
            sol.setImplementationSteps(steps.getValue().trim());
            sol.setBenefits(benefits.getValue().trim());
            organicService.save(sol);
            dialog.close();
            onSave.run();
            notifySuccess("Organic solution saved.");
        });
        save.addClassName("fc-btn-primary");
        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), save);
        dialog.open();
    }

    // --- 5. Awareness Articles Manager ---
    private Component buildArticlesManager() {
        Grid<AwarenessArticle> grid = createStyledGrid();
        grid.addColumn(AwarenessArticle::getTitle).setHeader("Title").setSortable(true).setAutoWidth(true);
        grid.addColumn(AwarenessArticle::getCategory).setHeader("Category").setSortable(true).setAutoWidth(true);
        grid.addColumn(AwarenessArticle::getAuthor).setHeader("Author").setAutoWidth(true);

        TextField search = createSearchField("Search awareness articles...");
        Runnable reload = () -> grid.setItems(articleService.search(search.getValue(), "All Topics"));
        search.addValueChangeListener(e -> reload.run());

        grid.addComponentColumn(article -> rowActions(
                () -> openInfoDialog(article.getTitle(), article.getSummary() + "\n\n" + article.getContent()),
                () -> openArticleForm(article, reload),
                () -> confirmDelete("Delete article '" + article.getTitle() + "'?", () -> {
                    articleService.deleteById(article.getId());
                    reload.run();
                    notifySuccess("Article deleted.");
                })
        )).setHeader("Actions").setAutoWidth(true);

        reload.run();
        return wrapManager(search, "Add Article", () -> openArticleForm(new AwarenessArticle(), reload), grid);
    }

    private void openArticleForm(AwarenessArticle article, Runnable onSave) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(article.getId() == null ? "Add Awareness Article" : "Edit Awareness Article");
        dialog.setWidth("min(640px, 95vw)");

        TextField title = new TextField("Article Title");
        title.setValue(nonNull(article.getTitle()));

        ComboBox<String> category = new ComboBox<>("Category");
        category.setItems(
                "Organic farming awareness", "Soil conservation", "Water conservation",
                "Sustainable agriculture", "Pesticide safety", "Seasonal farming tips"
        );
        category.setValue(article.getCategory());

        TextField author = new TextField("Author");
        author.setValue(article.getAuthor() != null ? article.getAuthor() : "FarmCare Agronomy Team");

        IntegerField readTime = new IntegerField("Read Time (min)");
        readTime.setValue(article.getReadTimeMinutes() > 0 ? article.getReadTimeMinutes() : 4);

        TextField imageUrl = new TextField("Image URL");
        imageUrl.setValue(nonNull(article.getImageUrl()));

        TextArea summary = new TextArea("Summary");
        summary.setValue(nonNull(article.getSummary()));

        TextArea content = new TextArea("Full Article Content");
        content.setValue(nonNull(article.getContent()));

        FormLayout form = new FormLayout(title, category, author, readTime, imageUrl, summary, content);
        form.setColspan(imageUrl, 2);
        form.setColspan(summary, 2);
        form.setColspan(content, 2);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            if (title.isEmpty() || category.isEmpty() || summary.isEmpty() || content.isEmpty()) {
                notifyError("Title, Category, Summary, and Content are required.");
                return;
            }
            article.setTitle(title.getValue().trim());
            article.setCategory(category.getValue());
            article.setAuthor(author.getValue().trim());
            article.setReadTimeMinutes(readTime.getValue() != null ? readTime.getValue() : 4);
            article.setImageUrl(imageUrl.getValue().trim());
            article.setSummary(summary.getValue().trim());
            article.setContent(content.getValue().trim());
            article.setPublishedDate(LocalDate.now());
            articleService.save(article);
            dialog.close();
            onSave.run();
            notifySuccess("Article saved.");
        });
        save.addClassName("fc-btn-primary");
        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), save);
        dialog.open();
    }

    // --- Shared UI Helpers ---
    private <T> Grid<T> createStyledGrid() {
        Grid<T> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setWidthFull();
        grid.setAllRowsVisible(true);
        return grid;
    }

    private TextField createSearchField(String placeholder) {
        TextField field = new TextField();
        field.setPlaceholder(placeholder);
        field.setPrefixComponent(VaadinIcon.SEARCH.create());
        field.setClearButtonVisible(true);
        field.setValueChangeMode(ValueChangeMode.LAZY);
        field.setWidth("300px");
        return field;
    }

    private VerticalLayout wrapManager(TextField search, String addLabel, Runnable onAdd, Grid<?> grid) {
        Button addBtn = new Button(addLabel, VaadinIcon.PLUS.create(), e -> onAdd.run());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClassName("fc-btn-primary");

        HorizontalLayout toolbar = new HorizontalLayout(search, addBtn);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.getStyle().set("flex-wrap", "wrap").set("gap", "0.75rem");

        VerticalLayout layout = new VerticalLayout(toolbar, grid);
        layout.setPadding(false);
        layout.setSpacing(true);
        return layout;
    }

    private HorizontalLayout rowActions(Runnable onView, Runnable onEdit, Runnable onDelete) {
        Button view = new Button(VaadinIcon.EYE.create(), e -> onView.run());
        view.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        view.getElement().setAttribute("aria-label", "View");

        Button edit = new Button(VaadinIcon.EDIT.create(), e -> onEdit.run());
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.getElement().setAttribute("aria-label", "Edit");

        Button del = new Button(VaadinIcon.TRASH.create(), e -> onDelete.run());
        del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        del.getElement().setAttribute("aria-label", "Delete");

        HorizontalLayout row = new HorizontalLayout(view, edit, del);
        row.setSpacing(false);
        return row;
    }

    private void openInfoDialog(String title, String body) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(title);
        dialog.setWidth("min(600px, 95vw)");
        Paragraph text = new Paragraph(body);
        text.getStyle().set("white-space", "pre-line").set("line-height", "1.6");
        dialog.add(text);
        dialog.getFooter().add(new Button("Close", e -> dialog.close()));
        dialog.open();
    }

    private void confirmDelete(String message, Runnable onConfirm) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Confirm Deletion");
        dialog.setText(message);
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> onConfirm.run());
        dialog.open();
    }

    private void notifySuccess(String msg) {
        Notification.show(msg, 2500, Notification.Position.TOP_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void notifyError(String msg) {
        Notification.show(msg, 3500, Notification.Position.TOP_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private String nonNull(String value) {
        return value != null ? value : "";
    }
}
