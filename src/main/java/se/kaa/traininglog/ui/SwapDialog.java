package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.logic.Text;
import se.kaa.traininglog.plan.Alternative;
import se.kaa.traininglog.plan.PlanItem;
import se.kaa.traininglog.service.TrainingService;

import java.util.List;
import java.util.function.Consumer;

/** Same muscles, different kit or grip. Picks an alternative for today only; the plan stays the same. */
class SwapDialog extends Dialog {

    SwapDialog(PlanItem item, String currentAlt, List<Alternative> alternatives, List<TrainingSession> history,
               Consumer<String> onPick) {
        setHeaderTitle("Swap " + item.name());
        Button close = new Button("×", e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Ui.aria(close, "Close");
        getHeader().add(close);
        setWidth("min(520px, 96vw)");

        Paragraph intro = new Paragraph("Same muscles, different kit or grip. Pick one for today; your plan stays the same for next time.");
        intro.addClassName("note");
        Div list = new Div();
        list.addClassName("cards");

        if (!Text.isBlank(currentAlt)) {
            list.add(row(item.name(), "Back to the planned exercise.", item.sets(), item.reps(), false,
                    TrainingService.lastFor(item.historyPattern(), history), () -> onPick.accept(null)));
        }
        for (Alternative a : alternatives) {
            boolean cur = a.name().equals(currentAlt);
            list.add(row(a.name(), a.why(), a.sets(), a.reps(), cur,
                    TrainingService.lastFor(Text.startsWith(a.name()), history), () -> onPick.accept(a.name())));
        }
        add(intro, list);
    }

    private NativeButton row(String name, String why, String sets, String reps, boolean current,
                             TrainingService.LastSeen last, Runnable pick) {
        Span title = new Span(name);
        title.getElement().getStyle().set("font-weight", "600");
        String sr = String.join(" × ", java.util.stream.Stream.of(sets, reps).filter(s -> !Text.isBlank(s)).toList());
        Span chip = new Span(sr);
        chip.addClassNames("chip", "num");
        Div top = new Div(title, chip);
        top.addClassName("alt-top");
        Span whySpan = new Span(why);
        whySpan.addClassName("alt-why");
        Span seen = new Span(current ? "Doing this today"
                : last.seen() ? "Last done " + Dates.shortDate(last.latestSession().getDate()) : "New to you");
        seen.addClassName("alt-seen");

        NativeButton b = new NativeButton();
        b.add(top, whySpan, seen);
        b.addClassName("alt");
        if (current) b.addClassName("cur");
        b.addClickListener(e -> {
            pick.run();
            close();
        });
        return b;
    }
}
