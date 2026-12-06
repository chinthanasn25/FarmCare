package com.farming.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;

/**
 * Consistent page banner header for dashboard and inner module views.
 */
public class PageHeader extends Div {

    public PageHeader(String badgeText, String title, String subtitle) {
        getStyle()
                .set("background", "linear-gradient(135deg, #FFFFFF 0%, #E8F5E9 100%)")
                .set("border", "1px solid #DCE7DF")
                .set("border-radius", "16px")
                .set("padding", "1.5rem 1.75rem")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        Span badge = new Span(badgeText);
        badge.addClassName("fc-badge");

        H2 heading = new H2(title);
        heading.getStyle().set("margin", "0.6rem 0 0.35rem 0").set("color", "#1B5E36");

        Paragraph sub = new Paragraph(subtitle);
        sub.getStyle().set("margin", "0").set("color", "#5C6B61").set("max-width", "760px");

        add(badge, heading, sub);
    }
}
