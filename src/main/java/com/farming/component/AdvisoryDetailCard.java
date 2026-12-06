package com.farming.component;

import java.util.function.Consumer;

import com.farming.entity.PesticideAdvisory;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Structured card displaying pesticide advisory compliance details, PPE, storage, and waiting period.
 */
public class AdvisoryDetailCard extends Div {

    public AdvisoryDetailCard(PesticideAdvisory advisory,
                              boolean saved,
                              boolean canSave,
                              Consumer<PesticideAdvisory> onSaveToggle) {
        addClassName("fc-card");
        getStyle().set("width", "100%");

        HorizontalLayout topRow = new HorizontalLayout();
        topRow.setWidthFull();
        topRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        topRow.setAlignItems(FlexComponent.Alignment.CENTER);
        topRow.getStyle().set("flex-wrap", "wrap").set("gap", "0.75rem");

        HorizontalLayout titleGroup = new HorizontalLayout();
        titleGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        titleGroup.setSpacing(true);
        H3 heading = new H3(advisory.getCrop().getName() + " — " + advisory.getPest().getName());
        heading.getStyle().set("margin", "0").set("color", "#1B5E36");

        Span statusBadge = new Span(advisory.getDataStatusLabel());
        statusBadge.addClassName("fc-badge");
        if (!advisory.isVerifiedRecord()) {
            statusBadge.addClassName("fc-badge-demo");
        }
        titleGroup.add(heading, statusBadge);

        topRow.add(titleGroup);

        if (canSave && onSaveToggle != null) {
            Button saveBtn = new Button(
                    saved ? "Saved Advisory" : "Save Advisory",
                    saved ? VaadinIcon.BOOKMARK.create() : VaadinIcon.BOOKMARK_O.create()
            );
            saveBtn.addClassName(saved ? "fc-btn-primary" : "fc-btn-secondary");
            saveBtn.addClickListener(e -> onSaveToggle.accept(advisory));
            topRow.add(saveBtn);
        }

        Div grid = new Div();
        grid.addClassName("fc-grid-2");
        grid.getStyle().set("margin-top", "1.1rem");

        grid.add(
                infoBlock("Registered Product Information", advisory.getRegisteredProductInfo(), VaadinIcon.CHECK_CIRCLE),
                infoBlock("Applicable Crop & Pest", advisory.getApplicableCropAndPest(), VaadinIcon.CHECK_CIRCLE),
                infoBlock("Product-Label Instructions", advisory.getProductLabelInstructions(), VaadinIcon.CLIPBOARD_TEXT),
                infoBlock("Safety Precautions", advisory.getSafetyPrecautions(), VaadinIcon.SHIELD),
                infoBlock("Protective Equipment (PPE)", advisory.getProtectiveEquipment(), VaadinIcon.USER_CHECK),
                infoBlock("Storage & Disposal Guidance", advisory.getStorageDisposalGuidance(), VaadinIcon.ARCHIVE),
                infoBlock("Waiting Period (PHI / REI)", advisory.getWaitingPeriodInfo(), VaadinIcon.CLOCK),
                infoBlock("Organic / IPM Priority Note",
                        advisory.getOrganicAlternativeNote() != null ? advisory.getOrganicAlternativeNote()
                                : "Scout pest threshold and apply preventive organic practices first.",
                        VaadinIcon.LIGHTBULB)
        );

        add(topRow, grid);
    }

    private Div infoBlock(String label, String body, VaadinIcon iconType) {
        Div box = new Div();
        box.getStyle()
                .set("background", "#F7FAF7")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "12px")
                .set("padding", "1rem");

        HorizontalLayout head = new HorizontalLayout(iconType.create(), new Span(label));
        head.setAlignItems(FlexComponent.Alignment.CENTER);
        head.setSpacing(true);
        head.getStyle().set("color", "#1B5E36").set("font-weight", "700").set("font-size", "0.9rem");

        Paragraph text = new Paragraph(body);
        text.getStyle()
                .set("margin", "0.5rem 0 0 0")
                .set("color", "#26332A")
                .set("font-size", "0.92rem")
                .set("line-height", "1.55");

        VerticalLayout wrap = new VerticalLayout(head, text);
        wrap.setPadding(false);
        wrap.setSpacing(false);
        box.add(wrap);
        return box;
    }
}
