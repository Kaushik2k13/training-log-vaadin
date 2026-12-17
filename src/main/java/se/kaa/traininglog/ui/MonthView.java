package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.logic.Weeks;
import se.kaa.traininglog.service.Today;
import se.kaa.traininglog.service.TrainingService;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "month", layout = MainLayout.class)
@PageTitle("Month · Training Log")
public class MonthView extends Div {

    private static final String[] LETTERS = {"M", "T", "W", "T", "F", "S", "S"};

    private final TrainingService training;
    private final Today today;
    private YearMonth month;
    private LocalDate selected;

    public MonthView(TrainingService training, Today today) {
        this.training = training;
        this.today = today;
        this.month = YearMonth.from(today.get());
        addClassName("view");
        render();
    }

    private void render() {
        removeAll();
        LocalDate now = today.get();
        LocalDate first = month.atDay(1);
        Map<LocalDate, List<TrainingSession>> byDate = training.between(first, month.atEndOfMonth()).stream()
                .collect(Collectors.groupingBy(TrainingSession::getDate));

        Button prev = new Button("‹", e -> { month = month.minusMonths(1); render(); });
        Ui.aria(prev, "Previous month");
        Button next = new Button("›", e -> { month = month.plusMonths(1); render(); });
        Ui.aria(next, "Next month");
        Div nav = new Div(prev, new H2(Dates.monthLong(month.getMonthValue()) + " " + month.getYear()), next);
        nav.addClassName("month-nav");

        Div cal = new Div();
        cal.addClassName("cal");
        cal.add(cell("h", "Wk"));
        for (String l : LETTERS) cal.add(cell("h", l));

        int lead = first.getDayOfWeek().getValue() - 1;
        int days = month.lengthOfMonth();
        int total = (int) Math.ceil((lead + days) / 7.0) * 7;
        int gymN = 0, bN = 0;
        for (int i = 0; i < total; i++) {
            if (i % 7 == 0) {
                Div wk = cell("wk", String.valueOf(Weeks.isoWeek(first.plusDays(i - lead))));
                cal.add(wk);
            }
            int dnum = i - lead + 1;
            if (dnum < 1 || dnum > days) {
                cal.add(cell("d blank", ""));
                continue;
            }
            LocalDate d = month.atDay(dnum);
            List<TrainingSession> es = byDate.getOrDefault(d, List.of());
            boolean gym = es.stream().anyMatch(s -> !s.isBouldering());
            boolean boulder = es.stream().anyMatch(TrainingSession::isBouldering);
            if (gym) gymN++;
            if (boulder) bN++;
            NativeButton b = new NativeButton(String.valueOf(dnum), e -> { selected = d; render(); });
            b.addClassNames("d", "num");
            if (gym) b.addClassName("gym");
            else if (boulder) b.addClassName("boulder");
            if (d.equals(now)) b.addClassName("today");
            if (d.equals(selected)) b.addClassName("sel");
            Ui.aria(b, Dates.shortDate(d) + (gym ? ", gym" : boulder ? ", bouldering" : ""));
            cal.add(b);
        }

        Div legend = new Div(legendItem("g", "Gym · " + gymN + (gymN == 1 ? " day" : " days")),
                legendItem("b", "Bouldering · " + bN + (bN == 1 ? " day" : " days")));
        legend.addClassName("legend");
        add(nav, cal, legend);

        if (selected != null && YearMonth.from(selected).equals(month)) {
            Div label = Ui.text(Dates.shortDate(selected));
            label.addClassName("group-label");
            Div cards = new Div();
            cards.addClassName("cards");
            List<TrainingSession> es = byDate.getOrDefault(selected, List.of());
            if (es.isEmpty()) {
                Div empty = Ui.text("Nothing logged on this day.");
                empty.addClassName("empty");
                cards.add(empty);
            } else {
                es.forEach(s -> cards.add(new SessionCard(s, training, true, this::render)));
            }
            LocalDate day = selected;
            Button mark = new Button("Just mark I went", e -> {
                training.logManual(day, "Gym", "", List.of());
                DataChanged.fire();
                Toast.show("Marked as a training day");
                render();
            });
            Button log = new Button("+ Log this day", e -> new ManualLogDialog(day, training, d -> render()).open());
            log.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            Div buttons = new Div(mark, log);
            buttons.addClassName("btn-row");
            add(label, cards, buttons);
        } else {
            Paragraph p = new Paragraph("Tap a day to see it or add a session.");
            p.addClassName("note");
            add(p);
        }
    }

    private static Div cell(String classes, String text) {
        Div d = Ui.text(text);
        for (String c : classes.split(" ")) d.addClassName(c);
        return d;
    }

    private static Span legendItem(String cls, String text) {
        Span s = new Span();
        Element i = new Element("i");
        i.getClassList().add(cls);
        s.getElement().appendChild(i);
        s.add(new Span(text));
        return s;
    }
}
