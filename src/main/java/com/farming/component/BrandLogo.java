package com.farming.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * Reusable FarmCare brand mark with a leaf-inspired icon and wordmark.
 */
public class BrandLogo extends Div {

    public BrandLogo() {
        addClassName("fc-brand");

        Div badge = new Div();
        badge.addClassName("fc-brand-badge");
        Icon leaf = VaadinIcon.LIGHTBULB.create();
        leaf.setSize("20px");
        badge.add(leaf);

        Span title = new Span("FarmCare");
        title.addClassName("fc-brand-title");

        add(badge, title);
    }
}
