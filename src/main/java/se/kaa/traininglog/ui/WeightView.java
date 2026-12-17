package se.kaa.traininglog.ui;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import se.kaa.traininglog.domain.WeightEntry;
import se.kaa.traininglog.logic.WeightTrend;
import se.kaa.traininglog.service.Today;
import se.kaa.traininglog.service.WeightService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Log a weigh-in whenever you step on the scale, and see how it moves over time. */
@Route(value = "weight", layout = MainLayout.class)
@PageTitle("Weight · Training Log")
public class WeightView extends Div {

    private static final int CHART_W = 520, CHART_H = 140, CHART_PAD = 12, CHART_POINTS = 30;

    private final WeightService weights;
    private final Today today;

    private final DatePicker date = new DatePicker("Date");
    private final NumberField kg = new NumberField("Weight");
    private final TextField note = new TextField("Note (optional)");
    private final Button save = new Button("Save weigh-in");
    private final Div summary = new Div();
    private final Div list = new Div();

    public WeightView(WeightService weights, Today today) {
        this.weights = weights;
        this.today = today;
        addClassName("view");

        date.setLocale(Dates.EN);
        date.setMax(today.get());
        date.setValue(today.get());
        date.addValueChangeListener(e -> prefillFor(e.getValue()));

        kg.setStep(0.1);
        kg.setMin(30);
        kg.setMax(250);
        kg.setStepButtonsVisible(true);
        kg.setSuffixComponent(new Span("kg"));
        kg.setPlaceholder("e.g. 74.5");
        kg.getElement().setAttribute("inputmode", "decimal");

        note.setPlaceholder("e.g. morning, before breakfast");
        note.setMaxLength(200);
        note.setWidthFull();

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> save());

        Div row = new Div(date, kg);
        row.addClassName("weight-row");
        Paragraph tip = new Paragraph("Weigh in at the same time of day, ideally in the morning. Day-to-day swings of 1 kg are normal; the trend over a few weeks is what counts.");
        tip.addClassName("note");
        Div form = new Div(new H3("Log a weigh-in"), row, note, save, tip);
        form.addClassName("panel");

        summary.addClassName("view");
        list.addClassName("cards");
        add(summary, form, list);
        prefillFor(date.getValue());
        render();
    }

    private void prefillFor(LocalDate d) {
        Optional<WeightEntry> existing = d == null ? Optional.empty() : weights.on(d);
        kg.setValue(existing.map(WeightEntry::getKg).orElse(null));
        note.setValue(existing.map(WeightEntry::getNote).orElse(""));
        save.setText(existing.isPresent() ? "Update this day’s weigh-in" : "Save weigh-in");
    }

    private void save() {
        LocalDate d = date.getValue();
        if (d == null) {
            date.setInvalid(true);
            date.setErrorMessage("Pick a date");
            return;
        }
        Double v = kg.getValue();
        if (v == null || v < 30 || v > 250) {
            kg.setInvalid(true);
            kg.setErrorMessage("Enter your weight in kg, e.g. 74.5");
            kg.focus();
            return;
        }
        weights.log(d, v, note.getValue().trim());
        Toast.show("Saved " + WeightTrend.kg(WeightTrend.round1(v)) + " kg for " + Dates.shortDate(d));
        DataChanged.fire();
        prefillFor(d);
        render();
    }

    private void render() {
        summary.removeAll();
        list.removeAll();
        List<WeightEntry> all = weights.all();
        Optional<WeightTrend.Summary> s = weights.summary();
        if (s.isEmpty()) {
            summary.add(Ui.text("No weigh-ins yet. Log your first one below.", "empty"));
            return;
        }
        WeightTrend.Summary sum = s.get();

        Div stats = new Div(
                stat("Latest", WeightTrend.kg(sum.latest().kg()) + " kg", Dates.shortDate(sum.latest().date())),
                stat("Since last", sum.sinceLast() == null ? "—" : WeightTrend.delta(sum.sinceLast()),
                        sum.sinceLast() == null ? "Needs a second weigh-in" : "Previous weigh-in"),
                stat("About 4 weeks", sum.sinceFourWeeks() == null ? "—" : WeightTrend.delta(sum.sinceFourWeeks()),
                        sum.fourWeeksRef() == null ? "Needs two weeks of data" : "Since " + Dates.monthDay(sum.fourWeeksRef())));
        stats.addClassName("stats");
        summary.add(stats);

        String pts = WeightTrend.polyline(weights.points(), CHART_POINTS, CHART_W, CHART_H, CHART_PAD);
        if (!pts.isEmpty()) {
            String last = pts.substring(pts.lastIndexOf(' ') + 1);
            String[] xy = last.split(",");
            Html chart = new Html("<svg class=\"wchart\" viewBox=\"0 0 " + CHART_W + " " + CHART_H + "\" role=\"img\""
                    + " aria-label=\"Weight over the last " + Math.min(CHART_POINTS, sum.count()) + " weigh-ins\">"
                    + "<polyline points=\"" + pts + "\" fill=\"none\" stroke=\"var(--accent)\" stroke-width=\"2.5\""
                    + " stroke-linejoin=\"round\" stroke-linecap=\"round\"/>"
                    + "<circle cx=\"" + xy[0] + "\" cy=\"" + xy[1] + "\" r=\"4.5\" fill=\"var(--accent)\"/></svg>");
            Span range = new Span("Range " + WeightTrend.kg(sum.min()) + "–" + WeightTrend.kg(sum.max()) + " kg · "
                    + sum.count() + (sum.count() == 1 ? " weigh-in" : " weigh-ins"));
            range.addClassName("note");
            Div box = new Div(chart, range);
            box.addClassName("panel");
            summary.add(box);
        } else {
            summary.add(Ui.text("Log another weigh-in to see the trend line.", "note"));
        }

        list.add(Ui.text("All weigh-ins", "group-label"));
        // Change shown on each row is versus the weigh-in before it.
        for (int i = 0; i < all.size(); i++) {
            WeightEntry e = all.get(i);
            Double older = i + 1 < all.size() ? all.get(i + 1).getKg() : null;
            list.add(row(e, older == null ? null : WeightTrend.round1(e.getKg() - older)));
        }
    }

    private Div row(WeightEntry e, Double change) {
        Div left = new Div();
        Element strong = new Element("strong");
        strong.setText(WeightTrend.kg(e.getKg()) + " kg");
        Element small = new Element("small");
        small.setText(Dates.shortDate(e.getDate()) + (e.getNote().isBlank() ? "" : " · " + e.getNote()));
        left.getElement().appendChild(strong, small);
        left.addClassName("sess-t");

        Span delta = new Span(change == null ? "" : WeightTrend.delta(change));
        delta.addClassNames("chip", "num");

        Button del = new Button("×", ev -> {
            ConfirmDialog c = new ConfirmDialog("Delete this weigh-in?",
                    WeightTrend.kg(e.getKg()) + " kg on " + Dates.shortDate(e.getDate()) + " will be removed.",
                    "Delete", ce -> {
                weights.delete(e);
                DataChanged.fire();
                Toast.show("Weigh-in deleted");
                prefillFor(date.getValue());
                render();
            });
            c.setConfirmButtonTheme("error primary");
            c.setCancelable(true);
            c.open();
        });
        del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        Ui.aria(del, "Delete weigh-in on " + Dates.shortDate(e.getDate()));

        Div right = new Div(delta, del);
        right.addClassName("wrow-right");
        Div row = new Div(left, right);
        row.addClassName("wrow");
        return row;
    }

    private static Div stat(String label, String value, String sub) {
        Div d = new Div(Ui.text(label, "stat-l"), Ui.text(value, "stat-v", "num"), Ui.text(sub, "stat-s"));
        d.addClassName("stat");
        return d;
    }
}
