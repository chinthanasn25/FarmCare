package com.farming.component;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Reusable media card with rounded imagery, category badge, metadata, and View Details button.
 */
public class MediaCard extends Div {

    public MediaCard(String imageUrl,
                     String badgeText,
                     String badgeExtraClass,
                     String title,
                     String description,
                     String metaLine,
                     Runnable onViewDetails) {
        addClassNames("fc-card", "fc-card-interactive");
        getStyle().set("display", "flex").set("flex-direction", "column").set("justify-content", "space-between");

        VerticalLayout top = new VerticalLayout();
        top.setPadding(false);
        top.setSpacing(true);

        Image img = new Image(imageUrl != null && !imageUrl.isBlank()
                ? imageUrl
                : "https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=900&q=80",
                title);
        img.addClassName("fc-card-image");

        Span badge = new Span(badgeText);
        badge.addClassName("fc-badge");
        if (badgeExtraClass != null && !badgeExtraClass.isBlank()) {
            badge.addClassName(badgeExtraClass);
        }

        H3 cardTitle = new H3(title);
        cardTitle.getStyle().set("margin", "0.25rem 0 0 0").set("color", "#1B5E36").set("font-size", "1.12rem");

        Paragraph desc = new Paragraph(description);
        desc.getStyle()
                .set("margin", "0")
                .set("color", "#5C6B61")
                .set("font-size", "0.92rem")
                .set("line-height", "1.55");

        top.add(img, badge, cardTitle, desc);

        VerticalLayout bottom = new VerticalLayout();
        bottom.setPadding(false);
        bottom.setSpacing(true);
        bottom.getStyle().set("margin-top", "1rem");

        if (metaLine != null && !metaLine.isBlank()) {
            Span meta = new Span(metaLine);
            meta.getStyle().set("font-size", "0.82rem").set("color", "#4CAF50").set("font-weight", "600");
            bottom.add(meta);
        }

        HorizontalLayout actionRow = new HorizontalLayout();
        actionRow.setWidthFull();
        actionRow.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        Button detailsBtn = new Button("View Details", VaadinIcon.ARROW_RIGHT.create(), e -> onViewDetails.run());
        detailsBtn.setIconAfterText(true);
        detailsBtn.addClassName("fc-btn-secondary");
        detailsBtn.setWidthFull();

        actionRow.add(detailsBtn);
        bottom.add(actionRow);

        add(top, bottom);
    }
}
