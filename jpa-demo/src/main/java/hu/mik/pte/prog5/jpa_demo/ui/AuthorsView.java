package hu.mik.pte.prog5.jpa_demo.ui;

import hu.mik.pte.prog5.jpa_demo.model.Author;
import hu.mik.pte.prog5.jpa_demo.model.AuthorProfile;
import hu.mik.pte.prog5.jpa_demo.model.Book;
import hu.mik.pte.prog5.jpa_demo.service.LibraryService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.util.List;
import java.util.Optional;

class AuthorsView extends SplitLayout {

    private final LibraryService service;
    private final Grid<Author> grid = new Grid<>();
    private final TextField name = new TextField("Name");
    private final VerticalLayout details = new VerticalLayout();

    AuthorsView(LibraryService service) {
        this.service = service;

        grid.addColumn(Author::getId).setHeader("ID").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Author::getName).setHeader("Name");
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                name.setValue(e.getValue().getName());
            }
            showDetails(e.getValue());
        });

        var add = new Button("Add", e -> {
            Author created = Safe.get(() -> service.createAuthor(name.getValue()), null);
            if (created != null) {
                refresh();
                grid.select(created);
            }
        });
        var rename = new Button("Rename", e -> selected().ifPresent(author -> {
            if (Safe.run(() -> service.renameAuthor(author.getId(), name.getValue()))) {
                refresh();
            }
        }));
        var delete = new Button("Delete", e -> selected().ifPresent(author -> {
            if (Safe.run(() -> service.deleteAuthor(author.getId()))) {
                refresh();
            }
        }));
        var reload = new Button("Refresh", e -> refresh());

        var toolbar = new HorizontalLayout(name, add, rename, delete, reload);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.BASELINE);
        toolbar.setWrap(true);

        var left = new VerticalLayout(toolbar, grid);
        left.setSizeFull();

        addToPrimary(left);
        addToSecondary(details);
        setSplitterPosition(60);
        setSizeFull();

        refresh();
    }

    void refresh() {
        grid.setItems(Safe.get(service::findAllAuthors, List.of()));
        showDetails(null);
    }

    private Optional<Author> selected() {
        return grid.getSelectedItems().stream().findFirst();
    }

    private void showDetails(Author author) {
        details.removeAll();
        if (author == null) {
            details.add(new Paragraph("Select an author."));
            return;
        }
        details.add(new H3(author.getName()));

        details.add(new H4("Profile"));
        Optional<AuthorProfile> profile = Safe.get(() -> service.findProfileOfAuthor(author.getId()), Optional.empty());
        profile.ifPresentOrElse(p -> {
            details.add(new Paragraph(p.getBio()));
            if (p.getWebsite() != null) {
                details.add(new Anchor(p.getWebsite(), p.getWebsite()));
            }
        }, () -> details.add(new Paragraph("No profile.")));

        details.add(new H4("Books"));
        Long count = Safe.get(() -> service.countBooksOfAuthor(author.getId()), null);
        if (count != null) {
            details.add(new Paragraph("Book count: " + count));
        }
        List<Book> books = Safe.get(() -> service.findBooksOfAuthor(author.getId()), List.of());
        if (books.isEmpty()) {
            details.add(new Paragraph("No books."));
        } else {
            var list = new UnorderedList();
            books.forEach(b -> list.add(new ListItem(b.getTitle() + " (" + b.getPublishedYear() + ")")));
            details.add(list);
        }
    }
}
