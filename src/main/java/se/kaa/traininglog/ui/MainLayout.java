package se.kaa.traininglog.ui;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.shared.Registration;
import se.kaa.traininglog.TrainingLogProperties;
import se.kaa.traininglog.logic.Weeks;
import se.kaa.traininglog.service.Today;
import se.kaa.traininglog.service.TrainingService;
import se.kaa.traininglog.service.WeightService;
import se.kaa.traininglog.logic.WeightTrend;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Sticky header with the week at a glance, the routed view in the middle, a tab bar at the bottom. */
public class MainLayout extends Div implements RouterLayout {

    private static final String[] LETTERS = {"M", "T", "W", "T", "F", "S", "S"};

    private final TrainingService training;
    private final Today today;
    private final TrainingLogProperties props;
    private final WeightService weights;

    private final Div weekStrip = new Div();
    private final Div goals = new Div();
    private final Main content = new Main();
    private Registration dataListener;

    public MainLayout(TrainingService training, Today today, TrainingLogProperties props, WeightService weights) {
        this.training = training;
        this.weights = weights;
        this.today = today;
        this.props = props;
        addClassName("shell");

        Span status = new Span("Saved");
        status.addClassName("status");
        Div topRow = new Div(new H1("Training Log"), status);
        topRow.addClassName("top-row");
        weekStrip.addClassName("week");
        goals.addClassName("goals");
        Div topIn = new Div(topRow, weekStrip, goals);
        topIn.addClassNames("top-in", "wrap");
        Header top = new Header(topIn);
        top.addClassName("top");

        content.addClassNames("content", "wrap");

        Div navWrap = new Div(
                navLink("Workout", VaadinIcon.CHECK_SQUARE_O, WorkoutView.class),
                navLink("History", VaadinIcon.LIST, HistoryView.class),
                navLink("Month", VaadinIcon.CALENDAR, MonthView.class),
                navLink("Weight", VaadinIcon.SCALE, WeightView.class));
        navWrap.addClassName("wrap");
        Footer nav = new Footer(navWrap);
        nav.addClassName("nav");

        add(top, content, nav);
        refreshHeader();
    }

    private static RouterLink navLink(String label, VaadinIcon icon, Class<? extends com.vaadin.flow.component.Component> view) {
        RouterLink link = new RouterLink(view);
        link.add(icon.create(), new Span(label));
        return link;
    }

    @Override
    public void showRouterLayoutContent(HasElement view) {
        content.removeAll();
        if (view != null) content.getElement().appendChild(view.getElement());
    }

    @Override
    protected void onAttach(AttachEvent e) {
        dataListener = DataChanged.listen(e.getUI(), this::refreshHeader);
    }

    @Override
    protected void onDetach(DetachEvent e) {
        if (dataListener != null) dataListener.remove();
    }

    void refreshHeader() {
        LocalDate now = today.get();
        Set<LocalDate> gym = training.gymDays();
        Set<LocalDate> boulder = training.boulderDays();
        List<LocalDate> week = Weeks.weekOf(now);

        weekStrip.removeAll();
        for (int i = 0; i < 7; i++) {
            LocalDate d = week.get(i);
            Div cell = new Div();
            cell.getElement().appendChild(el("span", LETTERS[i], null), el("b", String.valueOf(d.getDayOfMonth()), "num"));
            cell.addClassName("wd");
            if (d.equals(now)) cell.addClassName("today");
            String what = "no session";
            if (gym.contains(d)) { cell.addClassName("gym"); what = "gym"; }
            else if (boulder.contains(d)) { cell.addClassName("boulder"); what = "bouldering"; }
            cell.setTitle(Dates.shortDate(d) + ": " + what);
            weekStrip.add(cell);
        }

        int g = Weeks.count(week, gym::contains), b = Weeks.count(week, boulder::contains);
        int gymGoal = props.gymGoal(), boulderGoal = props.boulderGoal();
        int streak = Weeks.streak(now, gym, gymGoal);
        goals.removeAll();
        goals.add(goal("Gym ", g + "/" + gymGoal, g >= gymGoal),
                goal("Bouldering ", b + "/" + boulderGoal, b >= boulderGoal),
                goal("Week ", String.valueOf(Weeks.isoWeek(now)), false),
                streak > 0
                        ? goal("", streak + (streak == 1 ? " week" : " weeks") + " in a row with " + gymGoal + "+ gym days", false)
                        : new Span("Two gym days this week starts a streak"));
        weights.summary().ifPresent(w -> goals.add(goal("Weight ", WeightTrend.kg(w.latest().kg()) + " kg", false)));
    }

    private static Element el(String tag, String text, String cls) {
        Element e = new Element(tag);
        e.setText(text);
        if (cls != null) e.getClassList().add(cls);
        return e;
    }

    private static Span goal(String label, String value, boolean met) {
        Span s = new Span();
        s.getElement().appendChild(el("span", label, null), el("strong", value, "num"));
        if (met) s.addClassName("met");
        return s;
    }
}
