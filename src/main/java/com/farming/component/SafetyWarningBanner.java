package com.farming.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Prominent mandatory pesticide safety compliance warning banner.
 */
public class SafetyWarningBanner extends Div {

    public SafetyWarningBanner() {
        addClassName("fc-safety-banner");

        Icon warningIcon = VaadinIcon.WARNING.create();
        warningIcon.setSize("24px");
        warningIcon.getStyle().set("color", "#D97706").set("flex-shrink", "0").set("margin-top", "2px");

        VerticalLayout textCol = new VerticalLayout();
        textCol.setPadding(false);
        textCol.setSpacing(false);

        Span title = new Span("MANDATORY PESTICIDE SAFETY WARNING");
        title.getStyle().set("font-weight", "700").set("font-size", "0.9rem").set("letter-spacing", "0.02em");

        Span message = new Span(
                "Always follow the registered product label and verified agricultural recommendations. Never exceed the approved application instructions."
        );
        message.getStyle().set("font-size", "0.95rem").set("line-height", "1.5").set("margin-top", "0.2rem");

        textCol.add(title, message);
        add(warningIcon, textCol);
    }
}
