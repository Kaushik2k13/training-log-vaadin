package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.service.Today;
import se.kaa.traininglog.service.TrainingService;

import java.util.List;

@Route(value = "history", layout = MainLayout.class)
@PageTitle("History · Training Log")
public class HistoryView extends Div {

    private final TrainingService training;
    private final TextField search = new TextField();
    private final Div list = new Div();

    public HistoryView(TrainingService training, Today today) {
        this.training = training;
        addClassName("view");

        Button log = new Button("+ Log a session by hand", e ->
                new ManualLogDialog(today.get(), training, d -> renderList()).open());
        log.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        log.setWidthFull();

        search.setPlaceholder("Search sessions or exercises");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setWidthFull();
        Ui.aria(search, "Search sessions or exercises");
        search.addValueChangeListener(e -> renderList());

        list.addClassName("cards");
        add(log, search, list);
        renderList();
    }

    private void renderList() {
        list.removeAll();
        String q = search.getValue();
        List<TrainingSession> rows = training.search(q);
        if (rows.isEmpty()) {
            Div empty = Ui.text(q.isBlank() ? "No sessions yet. Tick a workout and save it." : "Nothing matches “" + q + "”.");
            empty.addClassName("empty");
            list.add(empty);
            return;
        }
        rows.forEach(s -> list.add(new SessionCard(s, training, false, this::renderList)));
    }
}
