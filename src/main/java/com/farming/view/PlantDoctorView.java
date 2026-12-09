package com.farming.view;

import com.farming.component.MainAppLayout;
import com.farming.component.MediaCard;
import com.farming.component.PageHeader;
import com.farming.entity.OrganicSolution;
import com.farming.entity.PlantScanRecord;
import com.farming.entity.UserAccount;
import com.farming.security.SecurityService;
import com.farming.service.*;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.HtmlComponent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * FarmCare AI Plant Doctor: Live camera capture, photo upload, secure backend AI vision analysis,
 * organic solutions integration, PDF report export, scan history, and AgriVoice handoff.
 */
@Route(value = "plant-doctor", layout = MainAppLayout.class)
@PageTitle("AI Plant Doctor | FarmCare")
@AnonymousAllowed
@JsModule("./js/farmcare-media.js")
public class PlantDoctorView extends VerticalLayout {

    private static final int MAX_UPLOAD_BYTES = 5 * 1024 * 1024;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final PlantDoctorService plantDoctorService;
    private final ScanReportPdfService pdfService;
    private final SecurityService securityService;
    private final ActivityService activityService;
    private final AgriVoiceSessionState agriVoiceSessionState;

    private final Div inputSection = new Div();
    private final Div resultsSection = new Div();
    private final Div statusBanner = new Div();
    private final ProgressBar loadingBar = new ProgressBar();

    // Camera UI
    private final HtmlComponent cameraVideo = new HtmlComponent("video");
    private final Image cameraCapturedPreview = new Image();
    private final Button openCameraBtn = new Button("Open Camera", VaadinIcon.CAMERA.create());
    private final Button captureBtn = new Button("Capture", VaadinIcon.CAMERA.create());
    private final Button retakeBtn = new Button("Retake", VaadinIcon.REFRESH.create());
    private final Button analyzeCameraBtn = new Button("Analyze", VaadinIcon.SEARCH.create());

    // Upload UI
    private final MemoryBuffer uploadBuffer = new MemoryBuffer();
    private final Upload upload = new Upload(uploadBuffer);
    private final Image uploadedPreview = new Image();
    private final Button changeUploadBtn = new Button("Change Image", VaadinIcon.UPLOAD.create());
    private final Button removeUploadBtn = new Button("Remove Image", VaadinIcon.TRASH.create());
    private final Button analyzeUploadBtn = new Button("Analyze", VaadinIcon.SEARCH.create());

    private byte[] selectedImageBytes;
    private String selectedMimeType;
    private PlantScanRecord currentResult;

    public PlantDoctorView(PlantDoctorService plantDoctorService,
                           ScanReportPdfService pdfService,
                           SecurityService securityService,
                           ActivityService activityService,
                           AgriVoiceSessionState agriVoiceSessionState) {
        this.plantDoctorService = plantDoctorService;
        this.pdfService = pdfService;
        this.securityService = securityService;
        this.activityService = activityService;
        this.agriVoiceSessionState = agriVoiceSessionState;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        getStyle().set("background", "#F7FAF7");

        Div container = new Div();
        container.addClassName("fc-container");

        PageHeader header = new PageHeader(
                "AI CROP HEALTH SCREENING",
                "FarmCare AI Plant Doctor",
                "Capture or upload a clear photo of a crop, leaf, or fruit to inspect suspected diseases, pest damage, " +
                "nutrient signs, and matching organic solutions."
        );

        HorizontalLayout topActions = new HorizontalLayout();
        topActions.setWidthFull();
        topActions.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        topActions.setAlignItems(FlexComponent.Alignment.CENTER);
        topActions.getStyle().set("margin-top", "1rem").set("flex-wrap", "wrap").set("gap", "0.75rem");

        Span aiStatusPill = new Span(plantDoctorService.isAiConfigured()
                ? "AI Vision Service: Connected"
                : "AI Vision Service: Server API key required (FARMCARE_AI_API_KEY)");
        aiStatusPill.addClassName("fc-badge");
        if (!plantDoctorService.isAiConfigured()) {
            aiStatusPill.addClassName("fc-badge-demo");
        }

        Button historyBtn = new Button("View Previous Scans", VaadinIcon.CLOCK.create(), e -> openHistoryDialog());
        historyBtn.addClassName("fc-btn-secondary");

        topActions.add(aiStatusPill, historyBtn);

        configureStatusAndLoading();
        buildInputOptions();

        resultsSection.setVisible(false);
        resultsSection.getStyle().set("margin-top", "1.5rem");

        container.add(header, topActions, statusBanner, loadingBar, inputSection, resultsSection);
        add(container);
    }

    private void configureStatusAndLoading() {
        statusBanner.setVisible(false);
        statusBanner.getStyle()
                .set("margin-top", "1rem")
                .set("padding", "0.95rem 1.2rem")
                .set("border-radius", "12px")
                .set("background", "#FFF8E6")
                .set("border", "1px solid #F59E0B")
                .set("color", "#92400E")
                .set("font-weight", "500");

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.getStyle().set("margin-top", "1rem");
    }

    private void buildInputOptions() {
        inputSection.addClassName("fc-card");
        inputSection.getStyle().set("margin-top", "1.25rem");

        Tab cameraTab = new Tab(VaadinIcon.CAMERA.create(), new Span(" Option A: Open Camera"));
        Tab uploadTab = new Tab(VaadinIcon.UPLOAD.create(), new Span(" Option B: Upload Photo"));
        Tabs modeTabs = new Tabs(cameraTab, uploadTab);
        modeTabs.setWidthFull();

        Div cameraPanel = buildCameraPanel();
        Div uploadPanel = buildUploadPanel();
        uploadPanel.setVisible(false);

        modeTabs.addSelectedChangeListener(e -> {
            boolean isCam = e.getSelectedTab() == cameraTab;
            cameraPanel.setVisible(isCam);
            uploadPanel.setVisible(!isCam);
            if (!isCam) {
                getElement().executeJs("window.farmcareMedia.stopCamera($0)", cameraVideo.getElement());
            }
        });

        inputSection.add(modeTabs, cameraPanel, uploadPanel);
    }

    private Div buildCameraPanel() {
        Div wrap = new Div();
        wrap.getStyle().set("margin-top", "1.25rem");

        Div frameBox = new Div();
        frameBox.addClassName("fc-camera-box");

        cameraVideo.getElement().setAttribute("playsinline", true);
        cameraVideo.getElement().setAttribute("muted", true);
        cameraVideo.addClassName("fc-camera-video");
        cameraVideo.setVisible(false);

        cameraCapturedPreview.addClassName("fc-scan-preview");
        cameraCapturedPreview.setVisible(false);

        Span placeholder = new Span("Click 'Open Camera' to start your mobile or laptop camera preview.");
        placeholder.getStyle().set("color", "#E8F5E9").set("padding", "1.5rem").set("text-align", "center");

        frameBox.add(placeholder, cameraVideo, cameraCapturedPreview);

        openCameraBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        openCameraBtn.addClassName("fc-btn-primary");
        openCameraBtn.addClickListener(e -> {
            statusBanner.setVisible(false);
            placeholder.setText("Requesting camera permission...");
            placeholder.setVisible(true);
            cameraCapturedPreview.setVisible(false);
            getElement().executeJs("window.farmcareMedia.startCamera($0, $1)",
                    cameraVideo.getElement(), getElement());
        });

        captureBtn.addClassName("fc-btn-secondary");
        captureBtn.setVisible(false);
        captureBtn.addClickListener(e -> getElement().executeJs(
                "window.farmcareMedia.capturePhoto($0, $1)",
                cameraVideo.getElement(), getElement()));

        retakeBtn.addClassName("fc-btn-secondary");
        retakeBtn.setVisible(false);
        retakeBtn.addClickListener(e -> {
            selectedImageBytes = null;
            selectedMimeType = null;
            cameraCapturedPreview.setVisible(false);
            retakeBtn.setVisible(false);
            analyzeCameraBtn.setVisible(false);
            openCameraBtn.click();
        });

        analyzeCameraBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        analyzeCameraBtn.addClassName("fc-btn-primary");
        analyzeCameraBtn.setVisible(false);
        analyzeCameraBtn.addClickListener(e -> runAnalysis());

        HorizontalLayout controls = new HorizontalLayout(openCameraBtn, captureBtn, retakeBtn, analyzeCameraBtn);
        controls.getStyle().set("margin-top", "1rem").set("flex-wrap", "wrap").set("gap", "0.65rem");

        wrap.add(frameBox, controls);
        return wrap;
    }

    private Div buildUploadPanel() {
        Div wrap = new Div();
        wrap.getStyle().set("margin-top", "1.25rem");

        upload.setAcceptedFileTypes("image/jpeg", "image/jpg", "image/png", "image/webp", ".jpg", ".jpeg", ".png", ".webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(MAX_UPLOAD_BYTES);
        upload.setDropLabel(new Span("Drop a crop or leaf photo here (JPG, JPEG, PNG, WEBP — max 5 MB)"));
        upload.setWidthFull();

        uploadedPreview.addClassName("fc-scan-preview");
        uploadedPreview.setVisible(false);
        uploadedPreview.getStyle().set("margin-top", "1rem").set("border", "1px solid #DCE7DF");

        upload.addSucceededListener(event -> {
            statusBanner.setVisible(false);
            String mime = event.getMIMEType();
            if (!isAllowedImageMime(mime, event.getFileName())) {
                showStatus("Unsupported image type. Please upload JPG, JPEG, PNG, or WEBP.");
                upload.clearFileList();
                return;
            }
            try {
                byte[] bytes = uploadBuffer.getInputStream().readAllBytes();
                if (bytes.length > MAX_UPLOAD_BYTES) {
                    showStatus("File size exceeds 5 MB limit.");
                    upload.clearFileList();
                    return;
                }
                selectedImageBytes = bytes;
                selectedMimeType = normalizeMime(mime, event.getFileName());
                uploadedPreview.setSrc("data:" + selectedMimeType + ";base64," + Base64.getEncoder().encodeToString(bytes));
                uploadedPreview.setVisible(true);
                changeUploadBtn.setVisible(true);
                removeUploadBtn.setVisible(true);
                analyzeUploadBtn.setVisible(true);
                upload.setVisible(false);
            } catch (IOException ex) {
                showStatus("Failed to read uploaded image: " + ex.getMessage());
            }
        });

        upload.addFileRejectedListener(event -> showStatus(event.getErrorMessage()));

        changeUploadBtn.addClassName("fc-btn-secondary");
        changeUploadBtn.setVisible(false);
        changeUploadBtn.addClickListener(e -> {
            upload.clearFileList();
            upload.setVisible(true);
        });

        removeUploadBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        removeUploadBtn.setVisible(false);
        removeUploadBtn.addClickListener(e -> resetUploadSelection());

        analyzeUploadBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        analyzeUploadBtn.addClassName("fc-btn-primary");
        analyzeUploadBtn.setVisible(false);
        analyzeUploadBtn.addClickListener(e -> runAnalysis());

        HorizontalLayout actions = new HorizontalLayout(changeUploadBtn, removeUploadBtn, analyzeUploadBtn);
        actions.getStyle().set("margin-top", "1rem").set("flex-wrap", "wrap").set("gap", "0.65rem");

        wrap.add(upload, uploadedPreview, actions);
        return wrap;
    }

    @ClientCallable
    public void onCameraReady() {
        cameraVideo.setVisible(true);
        captureBtn.setVisible(true);
        openCameraBtn.setVisible(false);
    }

    @ClientCallable
    public void onCameraError(String message) {
        cameraVideo.setVisible(false);
        captureBtn.setVisible(false);
        openCameraBtn.setVisible(true);
        showStatus(message);
    }

    @ClientCallable
    public void onPhotoCaptured(String dataUrl) {
        if (dataUrl == null || !dataUrl.contains(",")) {
            showStatus("Could not capture image from camera.");
            return;
        }
        String base64Part = dataUrl.substring(dataUrl.indexOf(',') + 1);
        selectedImageBytes = Base64.getDecoder().decode(base64Part);
        selectedMimeType = "image/jpeg";

        cameraVideo.setVisible(false);
        captureBtn.setVisible(false);
        cameraCapturedPreview.setSrc(dataUrl);
        cameraCapturedPreview.setVisible(true);
        retakeBtn.setVisible(true);
        analyzeCameraBtn.setVisible(true);
    }

    private void runAnalysis() {
        if (selectedImageBytes == null || selectedImageBytes.length == 0) {
            showStatus("Please capture or upload a photograph first.");
            return;
        }
        statusBanner.setVisible(false);
        loadingBar.setVisible(true);
        try {
            UserAccount currentUser = securityService.getCurrentAccount().orElse(null);
            PlantScanRecord result = plantDoctorService.analyzeImage(selectedImageBytes, selectedMimeType, currentUser);
            currentResult = result;
            agriVoiceSessionState.setActiveScanContext(result);

            if (currentUser != null) {
                activityService.log(
                        currentUser.getEmail(),
                        "AI Plant Doctor scanned: " + result.getDetectedCrop() + " (" + result.getSuspectedCondition() + ")",
                        "Plant Doctor",
                        "plant-doctor"
                );
            }
            renderAnalysisResult(result);
        } catch (AiConfigurationException ex) {
            showStatus(ex.getMessage());
        } catch (Exception ex) {
            showStatus("Unable to analyze photograph: " + ex.getMessage());
        } finally {
            loadingBar.setVisible(false);
        }
    }

    private void renderAnalysisResult(PlantScanRecord scan) {
        resultsSection.removeAll();
        resultsSection.setVisible(true);

        Div card = new Div();
        card.addClassName("fc-card");

        // Top warning if image unclear or low confidence
        if (!scan.isImageClear() || (scan.getConfidencePercent() != null && scan.getConfidencePercent() < 65)) {
            Div caution = new Div();
            caution.addClassName("fc-safety-banner");
            caution.getStyle().set("margin-bottom", "1.25rem");
            Icon warn = VaadinIcon.WARNING.create();
            warn.getStyle().set("color", "#D97706").set("flex-shrink", "0");
            Span msg = new Span(!scan.isImageClear()
                    ? "The uploaded image appears unclear or does not clearly show plant symptoms. Please take another close-up photo in natural daylight and consult an agricultural expert."
                    : "Visual confidence is low (" + scan.getConfidencePercent() + "%). Treat this as a preliminary screening only and verify with an agricultural extension officer before taking action.");
            caution.add(warn, msg);
            card.add(caution);
        }

        // Action Bar
        HorizontalLayout actionBar = buildResultActionBar(scan);

        // Header + Image Summary Grid
        Div topGrid = new Div();
        topGrid.addClassName("fc-grid-2");
        topGrid.getStyle().set("margin-top", "1.25rem");

        Image photo = new Image(
                "data:" + scan.getMimeType() + ";base64," + Base64.getEncoder().encodeToString(scan.getImageBytes()),
                "Analyzed crop photo"
        );
        photo.addClassName("fc-scan-preview");
        photo.getStyle().set("border", "1px solid #DCE7DF");

        VerticalLayout summaryCol = new VerticalLayout();
        summaryCol.setPadding(false);
        summaryCol.setSpacing(true);

        Span healthBadge = new Span("Status: " + scan.getHealthStatus());
        healthBadge.addClassName("fc-badge");
        if (!"Healthy".equalsIgnoreCase(scan.getHealthStatus())) {
            healthBadge.addClassName("fc-badge-demo");
        }

        H2 cropHeading = new H2("Suspected Crop: " + scan.getDetectedCrop());
        cropHeading.getStyle().set("margin", "0.35rem 0 0.2rem 0").set("color", "#1B5E36");

        H4 conditionHeading = new H4("Possible Issue: " + scan.getSuspectedCondition());
        conditionHeading.getStyle().set("margin", "0").set("color", "#26332A");

        if (scan.getConfidencePercent() != null) {
            Span conf = new Span("Model visual estimate: " + scan.getConfidencePercent() + "% (preliminary, not a lab confirmation)");
            conf.getStyle().set("font-size", "0.86rem").set("color", "#5C6B61");
            summaryCol.add(healthBadge, cropHeading, conditionHeading, conf);
        } else {
            Span conf = new Span("Preliminary visual screening — verify with an agricultural specialist.");
            conf.getStyle().set("font-size", "0.86rem").set("color", "#5C6B61");
            summaryCol.add(healthBadge, cropHeading, conditionHeading, conf);
        }

        summaryCol.add(infoBox("Severity Assessment (With Uncertainty)", scan.getSeverityAssessment()));
        topGrid.add(photo, summaryCol);

        // Detailed Report Grid (10 required areas)
        Div detailsGrid = new Div();
        detailsGrid.addClassName("fc-grid-2");
        detailsGrid.getStyle().set("margin-top", "1.25rem");
        detailsGrid.add(
                infoBox("Symptoms Detected", scan.getSymptomsDetected()),
                infoBox("Possible Causes", scan.getPossibleCauses()),
                infoBox("Recommended Preventive Measures", scan.getPreventiveMeasures()),
                infoBox("Organic Treatment & Natural Management", scan.getOrganicTreatmentOptions()),
                infoBox("Soil Health & Crop Management Suggestions", scan.getSoilAndCropSuggestions()),
                infoBox("Verified Chemical Pesticide Safety Note", scan.getChemicalSafetyNote())
        );

        // Trusted Reference Links
        Div refsBox = new Div();
        refsBox.getStyle()
                .set("margin-top", "1.25rem")
                .set("background", "#F7FAF7")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "12px")
                .set("padding", "1rem");
        H4 refTitle = new H4("Trusted Agricultural Reference Links");
        refTitle.getStyle().set("margin", "0 0 0.5rem 0").set("color", "#1B5E36");
        VerticalLayout linksCol = new VerticalLayout();
        linksCol.setPadding(false);
        linksCol.setSpacing(false);
        if (scan.getTrustedReferenceLinks() != null) {
            for (String line : scan.getTrustedReferenceLinks().split("\\R")) {
                String url = line.trim();
                if (url.startsWith("http")) {
                    Anchor a = new Anchor(url, url);
                    a.setTarget("_blank");
                    a.getStyle().set("color", "#1B5E36").set("font-size", "0.9rem").set("padding", "0.18rem 0");
                    linksCol.add(a);
                }
            }
        }
        refsBox.add(refTitle, linksCol);

        // Organic Solutions Integration Section
        Div organicIntegration = buildOrganicIntegrationSection(scan);

        card.add(actionBar, topGrid, detailsGrid, refsBox, organicIntegration);
        resultsSection.add(card);
    }

    private HorizontalLayout buildResultActionBar(PlantScanRecord scan) {
        UserAccount currentUser = securityService.getCurrentAccount().orElse(null);

        Button saveBtn = new Button(
                scan.isSavedToProfile() ? "Saved to Profile" : "Save Scan Result to Profile",
                VaadinIcon.CHECK_CIRCLE.create()
        );
        saveBtn.addClassName(scan.isSavedToProfile() ? "fc-btn-primary" : "fc-btn-secondary");
        saveBtn.addClickListener(e -> {
            if (currentUser == null) {
                Notification.show("Please login to save scan results to your Farmer Profile.", 3000, Notification.Position.TOP_END);
                UI.getCurrent().navigate(LoginView.class);
                return;
            }
            PlantScanRecord saved = plantDoctorService.saveToProfile(scan.getId(), currentUser.getId());
            currentResult = saved;
            saveBtn.setText("Saved to Profile");
            saveBtn.removeClassName("fc-btn-secondary");
            saveBtn.addClassName("fc-btn-primary");
            Notification.show("Scan result saved to your Farmer Profile.", 2500, Notification.Position.TOP_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        StreamResource pdfResource = new StreamResource("farmcare-plant-report.pdf", () -> {
            byte[] pdfBytes = pdfService.generatePdf(scan, currentUser);
            return new ByteArrayInputStream(pdfBytes);
        });
        Anchor pdfLink = new Anchor(pdfResource, "");
        pdfLink.getElement().setAttribute("download", true);
        Button pdfBtn = new Button("Download Analysis Report (PDF)", VaadinIcon.DOWNLOAD.create());
        pdfBtn.addClassName("fc-btn-secondary");
        pdfLink.add(pdfBtn);

        Button askAgriVoiceBtn = new Button("Ask AgriVoice About This Result", VaadinIcon.MICROPHONE.create(), e -> {
            agriVoiceSessionState.setActiveScanContext(scan);
            MainAppLayout layout = findMainLayout();
            if (layout != null) {
                layout.openAgriVoiceWithScan(scan);
            }
        });
        askAgriVoiceBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        askAgriVoiceBtn.addClassName("fc-btn-primary");

        Button anotherBtn = new Button("Analyze Another Image", VaadinIcon.REFRESH.create(), e -> {
            resultsSection.setVisible(false);
            resultsSection.removeAll();
            resetUploadSelection();
            cameraCapturedPreview.setVisible(false);
            retakeBtn.setVisible(false);
            analyzeCameraBtn.setVisible(false);
            openCameraBtn.setVisible(true);
            selectedImageBytes = null;
            selectedMimeType = null;
        });
        anotherBtn.addClassName("fc-btn-secondary");

        HorizontalLayout bar = new HorizontalLayout(saveBtn, pdfLink, askAgriVoiceBtn, anotherBtn);
        bar.setWidthFull();
        bar.getStyle().set("flex-wrap", "wrap").set("gap", "0.65rem");
        return bar;
    }

    private Div buildOrganicIntegrationSection(PlantScanRecord scan) {
        Div wrap = new Div();
        wrap.getStyle().set("margin-top", "1.5rem");

        HorizontalLayout head = new HorizontalLayout();
        head.setWidthFull();
        head.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        head.setAlignItems(FlexComponent.Alignment.CENTER);
        head.getStyle().set("flex-wrap", "wrap").set("gap", "0.75rem").set("margin-bottom", "0.85rem");

        H3 title = new H3("Recommended Organic & Biological Solutions from FarmCare");
        title.getStyle().set("margin", "0").set("color", "#1B5E36");

        Button exploreBtn = new Button("Explore Organic Solutions", VaadinIcon.ARROW_RIGHT.create(), e -> {
            String category = scan.getMatchedOrganicCategory() != null ? scan.getMatchedOrganicCategory() : "";
            if (!category.isBlank()) {
                UI.getCurrent().navigate("organic", QueryParameters.simple(Map.of("category", category)));
            } else {
                UI.getCurrent().navigate(OrganicSolutionsView.class);
            }
        });
        exploreBtn.setIconAfterText(true);
        exploreBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exploreBtn.addClassName("fc-btn-primary");

        head.add(title, exploreBtn);

        Div grid = new Div();
        grid.addClassName("fc-grid-3");
        List<OrganicSolution> solutions = plantDoctorService.findRelevantOrganicSolutions(scan);
        for (OrganicSolution sol : solutions) {
            grid.add(new MediaCard(
                    sol.getImageUrl(),
                    sol.getCategory(),
                    null,
                    sol.getTitle(),
                    sol.getSummary(),
                    sol.getBenefits(),
                    () -> UI.getCurrent().navigate("organic", QueryParameters.simple(Map.of("category", sol.getCategory())))
            ));
        }

        wrap.add(head, grid);
        return wrap;
    }

    private void openHistoryDialog() {
        UserAccount user = securityService.getCurrentAccount().orElse(null);
        if (user == null) {
            Notification.show("Please login to view your previous plant scans.", 3000, Notification.Position.TOP_END);
            UI.getCurrent().navigate(LoginView.class);
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Previous AI Plant Doctor Scans");
        dialog.setWidth("min(680px, 95vw)");

        VerticalLayout list = new VerticalLayout();
        list.setPadding(false);
        list.setSpacing(true);

        List<PlantScanRecord> history = plantDoctorService.findHistoryForUser(user.getId());
        if (history.isEmpty()) {
            list.add(new Paragraph("You have not run any AI Plant Doctor scans yet."));
        } else {
            for (PlantScanRecord item : history) {
                Div rowCard = new Div();
                rowCard.addClassName("fc-card");
                rowCard.setWidthFull();
                rowCard.getStyle().set("padding", "0.9rem");

                HorizontalLayout row = new HorizontalLayout();
                row.setWidthFull();
                row.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
                row.setAlignItems(FlexComponent.Alignment.CENTER);
                row.getStyle().set("flex-wrap", "wrap").set("gap", "0.6rem");

                VerticalLayout info = new VerticalLayout();
                info.setPadding(false);
                info.setSpacing(false);
                Span t = new Span(item.getDetectedCrop() + " — " + item.getSuspectedCondition());
                t.getStyle().set("font-weight", "700").set("color", "#1B5E36");
                Span meta = new Span(DATE_FMT.format(item.getCreatedAt()) + " • " + item.getHealthStatus()
                        + (item.isSavedToProfile() ? " • Saved" : ""));
                meta.getStyle().set("font-size", "0.82rem").set("color", "#5C6B61");
                info.add(t, meta);

                HorizontalLayout btns = new HorizontalLayout();
                Button viewBtn = new Button("Open Report", e -> {
                    currentResult = item;
                    agriVoiceSessionState.setActiveScanContext(item);
                    renderAnalysisResult(item);
                    dialog.close();
                });
                viewBtn.addClassName("fc-btn-secondary");

                Button delBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                    plantDoctorService.deleteScan(item.getId(), user.getId());
                    dialog.close();
                    openHistoryDialog();
                });
                delBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                btns.add(viewBtn, delBtn);

                row.add(info, btns);
                rowCard.add(row);
                list.add(rowCard);
            }
        }

        dialog.add(list);
        dialog.getFooter().add(new Button("Close", e -> dialog.close()));
        dialog.open();
    }

    private MainAppLayout findMainLayout() {
        return findAncestor(MainAppLayout.class);
    }

    private Div infoBox(String title, String text) {
        Div box = new Div();
        box.getStyle()
                .set("background", "#F7FAF7")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "12px")
                .set("padding", "0.95rem");
        H4 h = new H4(title);
        h.getStyle().set("margin", "0 0 0.4rem 0").set("color", "#1B5E36").set("font-size", "0.95rem");
        Paragraph p = new Paragraph(text != null && !text.isBlank() ? text : "-");
        p.getStyle().set("margin", "0").set("color", "#26332A").set("font-size", "0.9rem").set("line-height", "1.55");
        box.add(h, p);
        return box;
    }

    private void resetUploadSelection() {
        upload.clearFileList();
        upload.setVisible(true);
        uploadedPreview.setVisible(false);
        changeUploadBtn.setVisible(false);
        removeUploadBtn.setVisible(false);
        analyzeUploadBtn.setVisible(false);
        selectedImageBytes = null;
        selectedMimeType = null;
    }

    private void showStatus(String message) {
        statusBanner.setText(message);
        statusBanner.setVisible(true);
    }

    private boolean isAllowedImageMime(String mime, String fileName) {
        if (mime != null && (mime.equalsIgnoreCase("image/jpeg") || mime.equalsIgnoreCase("image/jpg")
                || mime.equalsIgnoreCase("image/png") || mime.equalsIgnoreCase("image/webp"))) {
            return true;
        }
        String lower = fileName != null ? fileName.toLowerCase() : "";
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp");
    }

    private String normalizeMime(String mime, String fileName) {
        if (mime != null && mime.startsWith("image/")) {
            return "image/jpg".equalsIgnoreCase(mime) ? "image/jpeg" : mime.toLowerCase();
        }
        String lower = fileName != null ? fileName.toLowerCase() : "";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }
}
