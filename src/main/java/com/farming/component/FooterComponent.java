package com.farming.component;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Reusable site footer with FarmCare project info, quick links, and agricultural safety disclaimer.
 */
public class FooterComponent extends Footer {

    public FooterComponent() {
        addClassName("fc-footer");
        getElement().setAttribute("id", "contact");

        Div inner = new Div();
        inner.addClassName("fc-footer-inner");

        Div grid = new Div();
        grid.addClassName("fc-grid-3");

        VerticalLayout colBrand = new VerticalLayout();
        colBrand.setPadding(false);
        colBrand.setSpacing(true);
        HorizontalLayout brandRow = new HorizontalLayout(VaadinIcon.LIGHTBULB.create(), new H3("FarmCare"));
        brandRow.setAlignItems(FlexComponent.Alignment.CENTER);
        brandRow.getStyle().set("color", "#FFFFFF");
        brandRow.getComponentAt(1).getElement().getStyle().set("color", "#FFFFFF").set("margin", "0");
        Paragraph desc = new Paragraph(
                "Pesticide Usage Advisory and Farming Awareness Organic System — helping farmers adopt safer pesticide compliance and ecological crop protection."
        );
        desc.getStyle().set("color", "rgba(255,255,255,0.78)").set("line-height", "1.6").set("margin", "0");
        colBrand.add(brandRow, desc);

        VerticalLayout colLinks = new VerticalLayout();
        colLinks.setPadding(false);
        colLinks.setSpacing(false);
        H4 linksTitle = new H4("Platform Modules");
        linksTitle.getStyle().set("color", "#FFFFFF").set("margin-top", "0");
        colLinks.add(
                linksTitle,
                footerLink("Pesticide Advisory", "advisory"),
                footerLink("Organic Solutions", "organic"),
                footerLink("Crop Information", "crops"),
                footerLink("Pest Information", "pests"),
                footerLink("Farming Awareness", "awareness")
        );

        VerticalLayout colContact = new VerticalLayout();
        colContact.setPadding(false);
        colContact.setSpacing(false);
        H4 contactTitle = new H4("Contact & Project Info");
        contactTitle.getStyle().set("color", "#FFFFFF").set("margin-top", "0");
        colContact.add(
                contactTitle,
                infoLine("Email: support@farmcare-agritech.org"),
                infoLine("Helpline: +91 1800-180-1551 (Kisan Call Demo)"),
                infoLine("Department of Computer Science & Engineering"),
                infoLine("Built with Java 21, Spring Boot, Vaadin 24 & MySQL")
        );

        grid.add(colBrand, colLinks, colContact);

        Hr divider = new Hr();
        divider.getStyle().set("border-color", "rgba(255,255,255,0.16)").set("margin", "2rem 0 1.25rem 0");

        Paragraph bottom = new Paragraph(
                "© 2026 FarmCare Agricultural Advisory System. Demonstration records are educational only; always verify registered product labels before application."
        );
        bottom.getStyle().set("color", "rgba(255,255,255,0.68)").set("font-size", "0.86rem").set("margin", "0");

        inner.add(grid, divider, bottom);
        add(inner);
    }

    private Span footerLink(String label, String route) {
        Span link = new Span(label);
        link.getStyle()
                .set("color", "rgba(255,255,255,0.82)")
                .set("cursor", "pointer")
                .set("padding", "0.3rem 0")
                .set("font-size", "0.92rem");
        link.addClickListener(e -> UI.getCurrent().navigate(route));
        return link;
    }

    private Span infoLine(String text) {
        Span s = new Span(text);
        s.getStyle()
                .set("color", "rgba(255,255,255,0.78)")
                .set("padding", "0.25rem 0")
                .set("font-size", "0.92rem");
        return s;
    }
}
