package hu.mik.pte.prog5.jpa_demo.ui;

import hu.mik.pte.prog5.jpa_demo.model.Author;
import hu.mik.pte.prog5.jpa_demo.model.Book;
import hu.mik.pte.prog5.jpa_demo.model.Genre;
import hu.mik.pte.prog5.jpa_demo.service.LibraryService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

class BooksView extends SplitLayout {

    private final LibraryService service;
    private final Grid<Book> grid = new Grid<>();
    private final TextField title = new TextField("Title");
    private final IntegerField year = new IntegerField("Year");
    private final ComboBox<Author> author = new ComboBox<>("Author");
    private final MultiSelectComboBox<Genre> genres = new MultiSelectComboBox<>("Genres");
    private final VerticalLayout details = new VerticalLayout();

    private List<Genre> allGenres = List.of();

    BooksView(LibraryService service) {
        this.service = service;

        grid.addColumn(Book::getId).setHeader("ID").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Book::getTitle).setHeader("Title");
        grid.addColumn(Book::getPublishedYear).setHeader("Year").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(BooksView::authorName).setHeader("Author");
        grid.asSingleSelect().addValueChangeListener(e -> showDetails(e.getValue()));

        author.setItemLabelGenerator(Author::getName);
        genres.setItemLabelGenerator(Genre::getName);

        var add = new Button("Add", e -> {
            if (author.getValue() == null) {
                Notification.show("Select an author.");
                return;
            }
            long authorId = author.getValue().getId();
            List<Long> genreIds = genres.getValue().stream().map(Genre::getId).toList();
            Book created = Safe.get(() -> service.createBook(title.getValue(), year.getValue(), authorId, genreIds), null);
            if (created != null) {
                refresh();
                grid.select(created);
            }
        });
        var delete = new Button("Delete", e -> selected().ifPresent(book -> {
            if (Safe.run(() -> service.deleteBook(book.getId()))) {
                refresh();
            }
        }));
        var reload = new Button("Refresh", e -> refresh());

        var toolbar = new HorizontalLayout(title, year, author, genres, add, delete, reload);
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
        author.setItems(Safe.get(service::findAllAuthors, List.of()));

        allGenres = Safe.get(service::findAllGenres, List.of());
        genres.setItems(allGenres);

        grid.setItems(Safe.get(service::findAllBooks, List.of()));
        showDetails(null);
    }

    private Optional<Book> selected() {
        return grid.getSelectedItems().stream().findFirst();
    }

    private void showDetails(Book book) {
        details.removeAll();
        if (book == null) {
            details.add(new Paragraph("Select a book."));
            return;
        }
        details.add(new H3(book.getTitle()));

        details.add(new H4("Author"));
        details.add(new Paragraph(authorName(book)));

        details.add(new H4("Genres"));
        List<Genre> bookGenres = Safe.get(() -> service.findGenresOfBook(book.getId()), List.of());
        if (bookGenres.isEmpty()) {
            details.add(new Paragraph("No genres."));
        }
        for (Genre genre : bookGenres) {
            var remove = new Button("Remove", e -> {
                if (Safe.run(() -> service.removeGenreFromBook(book.getId(), genre.getId()))) {
                    showDetails(book);
                }
            });
            remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            var row = new HorizontalLayout(new Span(genre.getName()), remove);
            row.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
            details.add(row);
        }

        Set<Long> assigned = bookGenres.stream().map(Genre::getId).collect(Collectors.toSet());
        var genreToAdd = new ComboBox<Genre>("Add genre");
        genreToAdd.setItemLabelGenerator(Genre::getName);
        genreToAdd.setItems(allGenres.stream().filter(g -> !assigned.contains(g.getId())).toList());
        var addGenre = new Button("Add", e -> {
            if (genreToAdd.getValue() != null
                    && Safe.run(() -> service.addGenreToBook(book.getId(), genreToAdd.getValue().getId()))) {
                showDetails(book);
            }
        });
        var addRow = new HorizontalLayout(genreToAdd, addGenre);
        addRow.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.BASELINE);
        details.add(addRow);
    }

    private static String authorName(Book book) {
        try {
            return book.getAuthor() == null ? "Unknown author." : book.getAuthor().getName();
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }
}
