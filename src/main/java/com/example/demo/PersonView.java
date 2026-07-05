package com.example.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.Lumo;

@Route("")
@PageTitle("Persons CRUD")
public class PersonView extends VerticalLayout {

    private final PersonRepository repo;

    private final Grid<Person> grid = new Grid<>(Person.class, false);
    private final TextField firstName = new TextField("First Name");
    private final TextField lastName = new TextField("Last Name");
    private final EmailField email = new EmailField("Email");
    private final Binder<Person> binder = new Binder<>(Person.class);

    private Person current;
    private boolean darkMode = false;

    public PersonView(PersonRepository repo) {
        this.repo = repo;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(buildHeader(), buildToolbar(), buildContent());
        configureForm();
        refreshGrid();
        clearForm();
    }

    private HorizontalLayout buildHeader() {
        var title = new H2("Persons");
        var darkToggle = new Button(new Icon(VaadinIcon.MOON));
        darkToggle.setTooltipText("Toggle dark mode");
        darkToggle.addClickListener(e -> {
            darkMode = !darkMode;
            darkToggle.setIcon(new Icon(darkMode ? VaadinIcon.SUN_O : VaadinIcon.MOON));
            var themeList = UI.getCurrent().getElement().getThemeList();
            if (darkMode) {
                themeList.add(Lumo.DARK);
            } else {
                themeList.remove(Lumo.DARK);
            }
        });

        var header = new HorizontalLayout(title, darkToggle);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        return header;
    }

    private HorizontalLayout buildToolbar() {
        var addBtn = new Button("Add New", new Icon(VaadinIcon.PLUS), e -> editPerson(new Person()));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return new HorizontalLayout(addBtn);
    }

    private HorizontalLayout buildContent() {
        configureGrid();

        var saveBtn = new Button("Save", e -> savePerson());
        var deleteBtn = new Button("Delete", e -> deletePerson());
        var cancelBtn = new Button("Cancel", e -> clearForm());

        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        var form = new FormLayout(firstName, lastName, email);
        var actions = new HorizontalLayout(saveBtn, deleteBtn, cancelBtn);
        actions.setPadding(false);

        var formPanel = new VerticalLayout(form, actions);
        formPanel.setPadding(true);
        formPanel.setSpacing(true);
        formPanel.setWidth("360px");
        formPanel.getStyle().set("border-left", "1px solid var(--lumo-contrast-10pct)");

        var content = new HorizontalLayout(grid, formPanel);
        content.setSizeFull();
        content.setFlexGrow(1, grid);
        return content;
    }

    private void configureGrid() {
        grid.addColumn(Person::getFirstName).setHeader("First Name").setSortable(true).setAutoWidth(true);
        grid.addColumn(Person::getLastName).setHeader("Last Name").setSortable(true).setAutoWidth(true);
        grid.addColumn(Person::getEmail).setHeader("Email").setSortable(true).setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(e -> editPerson(e.getValue()));
        grid.setSizeFull();
    }

    private void configureForm() {
        binder.forField(firstName)
            .asRequired("First name is required")
            .bind(Person::getFirstName, Person::setFirstName);
        binder.forField(lastName)
            .asRequired("Last name is required")
            .bind(Person::getLastName, Person::setLastName);
        binder.forField(email)
            .withValidator(new EmailValidator("Enter a valid email or leave empty", true))
            .bind(Person::getEmail, Person::setEmail);
    }

    private void editPerson(Person person) {
        if (person == null) {
            clearForm();
            return;
        }
        current = person;
        binder.readBean(current);
    }

    private void savePerson() {
        if (current == null) return;
        if (binder.writeBeanIfValid(current)) {
            repo.save(current);
            refreshGrid();
            clearForm();
            Notification.show("Saved successfully", 2000, Notification.Position.BOTTOM_CENTER);
        }
    }

    private void deletePerson() {
        if (current == null || current.getId() == null) return;
        repo.delete(current);
        refreshGrid();
        clearForm();
        Notification.show("Deleted", 2000, Notification.Position.BOTTOM_CENTER);
    }

    private void clearForm() {
        current = null;
        binder.readBean(new Person());
        grid.asSingleSelect().clear();
    }

    private void refreshGrid() {
        grid.setItems(repo.findAll());
    }
}
