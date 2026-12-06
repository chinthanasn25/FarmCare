package com.farming.component;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Reusable KPI overview card with optional click navigation.
 */
public class StatCard extends Div {

    public StatCard(String label, String value, String subtitle, VaadinIcon iconType, String targetRoute) {
        addClassNames("fc-card", "fc-card-interactive");
        getStyle().set("cursor", targetRoute != null ? "pointer" : "default");

        Div iconBox = new Div();
        iconBox.addClassName("fc-stat-icon");
        Icon icon = iconType.create();
        icon.setSize("22px");
        iconBox.add(icon);

        Span titleSpan = new Span(label);
        titleSpan.getStyle().set("color", "#5C6B61").set("font-size", "0.88rem").set("font-weight", "600");

        H2 valueHeading = new H2(value);
        valueHeading.getStyle().set("margin", "0.2rem 0").set("color", "#1B5E36").set("font-size", "1.9rem");

        Span subSpan = new Span(subtitle);
        subSpan.getStyle().set("color", "#4CAF50").set("font-size", "0.82rem").set("font-weight", "500");

        VerticalLayout textCol = new VerticalLayout(titleSpan, valueHeading, subSpan);
        textCol.setPadding(false);
        textCol.setSpacing(false);

        HorizontalLayout row = new HorizontalLayout(textCol, iconBox);
        row.setWidthFull();
        row.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        row.setAlignItems(FlexComponent.Alignment.START);

        add(row);

        if (targetRoute != null && !targetRoute.isBlank()) {
            addClickListener(e -> UI.getCurrent().navigate(targetRoute));
        }
    }
}
